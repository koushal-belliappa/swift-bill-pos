package com.swiftbill.pos.service;

import com.swiftbill.pos.dto.CouponValidationResponse;
import com.swiftbill.pos.exception.AppException;
import com.swiftbill.pos.model.Coupon;
import com.swiftbill.pos.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponValidationResponse validate(String code, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCodeIgnoreCaseAndActiveTrue(code)
                .orElseThrow(() -> AppException.badRequest("Coupon code '" + code + "' is not valid or has expired"));

        // Check expiry
        if (coupon.getExpiryDate() != null && coupon.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw AppException.badRequest("Coupon '" + code + "' has expired");
        }

        // Check minimum order
        if (coupon.getMinimumOrder() != null && subtotal.compareTo(coupon.getMinimumOrder()) < 0) {
            throw AppException.badRequest(
                    "Minimum order of ₹" + coupon.getMinimumOrder() + " required for coupon '" + code + "'. " +
                    "Current subtotal: ₹" + subtotal);
        }

        BigDecimal discount;
        if (coupon.getType() == Coupon.CouponType.PERCENTAGE) {
            discount = subtotal.multiply(coupon.getValue()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            if (coupon.getMaximumDiscount() != null) {
                discount = discount.min(coupon.getMaximumDiscount());
            }
        } else {
            discount = coupon.getValue();
        }
        discount = discount.min(subtotal); // Cannot discount more than subtotal

        return CouponValidationResponse.builder()
                .valid(true)
                .message("Coupon applied successfully! You save ₹" + discount)
                .discountAmount(discount)
                .couponCode(coupon.getCode())
                .couponType(coupon.getType().name())
                .build();
    }

    public List<Coupon> getAllCoupons() {
        return couponRepository.findAll();
    }
}
