package com.swiftbill.pos.controller;

import com.swiftbill.pos.dto.CouponValidationResponse;
import com.swiftbill.pos.model.Coupon;
import com.swiftbill.pos.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/validate")
    public ResponseEntity<CouponValidationResponse> validateCoupon(@RequestBody Map<String, String> body) {
        String code = body.get("code");
        BigDecimal subtotal = new BigDecimal(body.getOrDefault("subtotal", "0"));
        return ResponseEntity.ok(couponService.validate(code, subtotal));
    }

    @GetMapping
    public ResponseEntity<List<Coupon>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }
}
