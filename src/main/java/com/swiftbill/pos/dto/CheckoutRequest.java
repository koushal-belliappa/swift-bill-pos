package com.swiftbill.pos.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CheckoutRequest {
    private List<CartItemDto> items;
    private String couponCode;
    private List<PaymentDto> payments;
    private String cashierName;
    private String customerPhone;

    @Data
    public static class CartItemDto {
        private Long productId;
        private Integer quantity;
    }

    @Data
    public static class PaymentDto {
        private String method; // CASH, UPI, CARD
        private BigDecimal amount;
        private String referenceId;
        private BigDecimal cashTendered;
    }
}
