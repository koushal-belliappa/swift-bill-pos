package com.swiftbill.pos.service;

import com.swiftbill.pos.dto.CheckoutRequest;
import com.swiftbill.pos.dto.OrderResponse;
import com.swiftbill.pos.exception.AppException;
import com.swiftbill.pos.model.*;
import com.swiftbill.pos.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final CouponService couponService;

    private static final BigDecimal GST_RATE        = new BigDecimal("0.18");
    private static final BigDecimal LOYALTY_THRESHOLD = new BigDecimal("2000");
    private static final BigDecimal LOYALTY_RATE     = new BigDecimal("0.05");

    @Transactional
    public OrderResponse checkout(CheckoutRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw AppException.badRequest("Cart is empty. Please add items before checkout.");
        }

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        // 1. Validate & deduct stock atomically
        for (CheckoutRequest.CartItemDto cartItem : request.getItems()) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> AppException.notFound("Product not found: " + cartItem.getProductId()));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw AppException.badRequest("Product '" + product.getName() + "' is no longer available.");
            }
            if (product.getStock() < cartItem.getQuantity()) {
                throw AppException.conflict(
                        "Insufficient stock for '" + product.getName() + "'. " +
                        "Available: " + product.getStock() + ", Requested: " + cartItem.getQuantity());
            }
            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);

            BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            subtotal = subtotal.add(lineTotal);

            orderItems.add(OrderItem.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .productSku(product.getSku())
                    .unitPrice(product.getPrice())
                    .quantity(cartItem.getQuantity())
                    .lineTotal(lineTotal)
                    .build());
        }

        // 2. Coupon
        BigDecimal couponDiscount = BigDecimal.ZERO;
        String appliedCouponCode = null;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            var couponResult = couponService.validate(request.getCouponCode(), subtotal);
            couponDiscount = couponResult.getDiscountAmount();
            appliedCouponCode = request.getCouponCode().toUpperCase();
        }

        // 3. Loyalty discount
        BigDecimal afterCoupon = subtotal.subtract(couponDiscount);
        BigDecimal loyaltyDiscount = BigDecimal.ZERO;
        if (afterCoupon.compareTo(LOYALTY_THRESHOLD) >= 0) {
            loyaltyDiscount = afterCoupon.multiply(LOYALTY_RATE).setScale(2, RoundingMode.HALF_UP);
        }

        // 4. GST back-calculation (GST included in price)
        BigDecimal taxable = afterCoupon.subtract(loyaltyDiscount);
        BigDecimal base    = taxable.divide(BigDecimal.ONE.add(GST_RATE), 2, RoundingMode.HALF_UP);
        BigDecimal totalGst = taxable.subtract(base);
        BigDecimal cgst = totalGst.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        BigDecimal sgst = totalGst.subtract(cgst);

        // 5. Round-off total
        BigDecimal total = taxable.setScale(0, RoundingMode.HALF_UP);

        // 6. Validate payment sum
        if (request.getPayments() == null || request.getPayments().isEmpty()) {
            throw AppException.badRequest("At least one payment method is required.");
        }
        BigDecimal paymentTotal = request.getPayments().stream()
                .map(CheckoutRequest.PaymentDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (paymentTotal.compareTo(total) < 0) {
            throw AppException.badRequest(
                    "Payment of ₹" + paymentTotal + " is insufficient. Total due: ₹" + total);
        }

        String cleanPhone = (request.getCustomerPhone() != null && !request.getCustomerPhone().isBlank())
                ? request.getCustomerPhone().trim()
                : null;

        // 7. Save order
        Order order = Order.builder()
                .invoiceNumber(generateInvoiceNumber())
                .subtotal(subtotal)
                .couponDiscount(couponDiscount)
                .loyaltyDiscount(loyaltyDiscount)
                .cgst(cgst)
                .sgst(sgst)
                .totalAmount(total)
                .couponCode(appliedCouponCode)
                .status(Order.OrderStatus.COMPLETED)
                .cashierName(request.getCashierName() != null ? request.getCashierName() : "Cashier")
                .customerPhone(cleanPhone)
                .items(new ArrayList<>())
                .payments(new ArrayList<>())
                .build();
        order = orderRepository.save(order);

        // 8. Save items
        final Order saved = order;
        for (OrderItem item : orderItems) {
            item.setOrder(saved);
        }
        orderItemRepository.saveAll(orderItems);
        order.setItems(orderItems);

        // 9. Save payments
        List<Payment> payments = new ArrayList<>();
        for (CheckoutRequest.PaymentDto pd : request.getPayments()) {
            Payment.PaymentMethod method;
            try {
                method = Payment.PaymentMethod.valueOf(pd.getMethod().toUpperCase());
            } catch (Exception e) {
                throw AppException.badRequest("Invalid payment method: " + pd.getMethod());
            }
            BigDecimal changeDue = BigDecimal.ZERO;
            if (method == Payment.PaymentMethod.CASH && pd.getCashTendered() != null) {
                changeDue = pd.getCashTendered().subtract(total).max(BigDecimal.ZERO);
            }
            payments.add(Payment.builder()
                    .order(saved)
                    .method(method)
                    .amount(pd.getAmount())
                    .referenceId(pd.getReferenceId())
                    .cashTendered(pd.getCashTendered())
                    .changeDue(changeDue)
                    .build());
        }
        order.setPayments(payments);
        order = orderRepository.save(order);

        log.info("Order {} checked out. Total: ₹{}", order.getInvoiceNumber(), total);
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(String search) {
        return orderRepository.searchOrders(search == null ? "" : search)
                .stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        return OrderResponse.from(orderRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Order not found: " + id)));
    }

    @Transactional
    public OrderResponse refundOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Order not found: " + id));
        if (order.getStatus() == Order.OrderStatus.REFUNDED) {
            throw AppException.conflict("Order " + order.getInvoiceNumber() + " is already refunded.");
        }
        // Restore stock
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                productRepository.findById(item.getProductId()).ifPresent(p -> {
                    p.setStock(p.getStock() + item.getQuantity());
                    productRepository.save(p);
                });
            }
        }
        order.setStatus(Order.OrderStatus.REFUNDED);
        order = orderRepository.save(order);
        log.info("Order {} refunded. Stock restored.", order.getInvoiceNumber());
        return OrderResponse.from(order);
    }

    @Transactional
    public OrderResponse updateCustomerPhone(Long id, String customerPhone) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Order not found: " + id));
        String cleanPhone = (customerPhone != null && !customerPhone.isBlank())
                ? customerPhone.trim()
                : null;
        order.setCustomerPhone(cleanPhone);
        return OrderResponse.from(orderRepository.save(order));
    }

    private synchronized String generateInvoiceNumber() {
        int year = LocalDate.now(ZoneId.of("Asia/Kolkata")).getYear();
        String prefix = "INV-" + year + "-";
        int maxSeq = 1000;
        for (String inv : orderRepository.findAllInvoiceNumbers()) {
            if (inv != null && inv.startsWith(prefix)) {
                try {
                    int seq = Integer.parseInt(inv.substring(prefix.length()));
                    if (seq >= maxSeq) maxSeq = seq + 1;
                } catch (NumberFormatException ignored) {}
            }
        }
        return prefix + maxSeq;
    }
}
