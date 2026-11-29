package com.swiftbill.pos.dto;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class AnalyticsSummaryDto {
    private BigDecimal todayRevenue;
    private Long todayOrders;
    private BigDecimal averageOrderValue;
    private BigDecimal totalRevenue;
    private Long totalOrders;
    private Map<String, BigDecimal> paymentMethodBreakdown;
    private List<TopProductDto> topProducts;
    private List<LowStockDto> lowStockProducts;

    @Data
    @Builder
    public static class TopProductDto {
        private Long productId;
        private String productName;
        private Long totalQuantity;
        private BigDecimal totalRevenue;
    }

    @Data
    @Builder
    public static class LowStockDto {
        private Long productId;
        private String productName;
        private String sku;
        private Integer stock;
    }
}
