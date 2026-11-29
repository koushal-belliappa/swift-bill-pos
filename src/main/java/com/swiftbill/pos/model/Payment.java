package com.swiftbill.pos.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    private String referenceId;

    @Column(precision = 10, scale = 2)
    private BigDecimal cashTendered;

    @Column(precision = 10, scale = 2)
    private BigDecimal changeDue;

    public enum PaymentMethod {
        CASH, UPI, CARD, SPLIT
    }
}
