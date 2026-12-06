package com.swiftbill.pos.service;

import com.swiftbill.pos.dto.AnalyticsSummaryDto;
import com.swiftbill.pos.repository.OrderItemRepository;
import com.swiftbill.pos.repository.OrderRepository;
import com.swiftbill.pos.repository.PaymentRepository;
import com.swiftbill.pos.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public AnalyticsSummaryDto getSummary() {
        LocalDateTime startOfDay = LocalDate.now(ZoneId.of("Asia/Kolkata")).atStartOfDay();

        // Today stats — safely handle null from DB
        BigDecimal todayRevenue = orderRepository.sumTodayRevenue(startOfDay);
        if (todayRevenue == null) todayRevenue = BigDecimal.ZERO;
        Long todayOrders = orderRepository.countTodayOrders(startOfDay);
        if (todayOrders == null) todayOrders = 0L;

        // All-time stats — iterate in memory to avoid complex JPQL enum references
        List<com.swiftbill.pos.model.Order> allOrders = orderRepository.findAll();
        long totalOrders = allOrders.stream()
                .filter(o -> o.getStatus() == com.swiftbill.pos.model.Order.OrderStatus.COMPLETED)
                .count();
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> o.getStatus() == com.swiftbill.pos.model.Order.OrderStatus.COMPLETED)
                .map(com.swiftbill.pos.model.Order::getTotalAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal avgOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // Payment method breakdown
        Map<String, BigDecimal> paymentBreakdown = new LinkedHashMap<>();
        try {
            paymentRepository.findPaymentMethodBreakdown().forEach(row -> {
                if (row[0] != null && row[1] != null) {
                    paymentBreakdown.put(row[0].toString(), (BigDecimal) row[1]);
                }
            });
        } catch (Exception ignored) {}

        // Top 5 selling products
        List<AnalyticsSummaryDto.TopProductDto> topProducts = new ArrayList<>();
        try {
            List<Object[]> topRaw = orderItemRepository.findTopSellingProducts();
            int limit = Math.min(5, topRaw.size());
            for (int i = 0; i < limit; i++) {
                Object[] row = topRaw.get(i);
                if (row[0] != null) {
                    topProducts.add(AnalyticsSummaryDto.TopProductDto.builder()
                            .productId((Long) row[0])
                            .productName(row[1] != null ? (String) row[1] : "Unknown")
                            .totalQuantity(((Number) row[2]).longValue())
                            .totalRevenue(row[3] != null ? (BigDecimal) row[3] : BigDecimal.ZERO)
                            .build());
                }
            }
        } catch (Exception ignored) {}

        // Low stock products
        List<AnalyticsSummaryDto.LowStockDto> lowStockList = new ArrayList<>();
        try {
            lowStockList = productRepository.findLowStockProducts()
                    .stream().map(p -> AnalyticsSummaryDto.LowStockDto.builder()
                            .productId(p.getId())
                            .productName(p.getName())
                            .sku(p.getSku())
                            .stock(p.getStock())
                            .build())
                    .toList();
        } catch (Exception ignored) {}

        return AnalyticsSummaryDto.builder()
                .todayRevenue(todayRevenue)
                .todayOrders(todayOrders)
                .averageOrderValue(avgOrderValue)
                .totalRevenue(totalRevenue)
                .totalOrders(totalOrders)
                .paymentMethodBreakdown(paymentBreakdown)
                .topProducts(topProducts)
                .lowStockProducts(lowStockList)
                .build();
    }
}
