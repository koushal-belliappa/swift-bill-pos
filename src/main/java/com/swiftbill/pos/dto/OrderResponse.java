package com.swiftbill.pos.dto;

import com.swiftbill.pos.model.Order;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private String invoiceNumber;
    private BigDecimal subtotal;
    private BigDecimal couponDiscount;
    private BigDecimal loyaltyDiscount;
    private BigDecimal cgst;
    private BigDecimal sgst;
    private BigDecimal totalAmount;
    private String couponCode;
    private String status;
    private String cashierName;
    private String customerPhone;
    private List<OrderItemDto> items;
    private List<PaymentDto> payments;
    private OffsetDateTime createdAt;

    @Data
    @Builder
    public static class OrderItemDto {
        private Long productId;
        private String productName;
        private String productSku;
        private BigDecimal unitPrice;
        private Integer quantity;
        private BigDecimal lineTotal;
    }

    @Data
    @Builder
    public static class PaymentDto {
        private String method;
        private BigDecimal amount;
        private String referenceId;
        private BigDecimal cashTendered;
        private BigDecimal changeDue;
    }

    public static OrderResponse from(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .invoiceNumber(order.getInvoiceNumber())
                .subtotal(order.getSubtotal())
                .couponDiscount(order.getCouponDiscount())
                .loyaltyDiscount(order.getLoyaltyDiscount())
                .cgst(order.getCgst())
                .sgst(order.getSgst())
                .totalAmount(order.getTotalAmount())
                .couponCode(order.getCouponCode())
                .status(order.getStatus().name())
                .cashierName(order.getCashierName())
                .customerPhone(order.getCustomerPhone())
                .createdAt(order.getCreatedAt() == null ? null : order.getCreatedAt().atZone(ZoneId.of("Asia/Kolkata")).toOffsetDateTime())
                .items(order.getItems() == null ? List.of() : order.getItems().stream().map(item ->
                        OrderItemDto.builder()
                                .productId(item.getProductId())
                                .productName(item.getProductName())
                                .productSku(item.getProductSku())
                                .unitPrice(item.getUnitPrice())
                                .quantity(item.getQuantity())
                                .lineTotal(item.getLineTotal())
                                .build()
                ).toList())
                .payments(order.getPayments() == null ? List.of() : order.getPayments().stream().map(p ->
                        PaymentDto.builder()
                                .method(p.getMethod().name())
                                .amount(p.getAmount())
                                .referenceId(p.getReferenceId())
                                .cashTendered(p.getCashTendered())
                                .changeDue(p.getChangeDue())
                                .build()
                ).toList())
                .build();
    }
}
