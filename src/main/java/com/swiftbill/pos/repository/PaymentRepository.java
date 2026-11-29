package com.swiftbill.pos.repository;

import com.swiftbill.pos.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query("SELECT p.method, SUM(p.amount) FROM Payment p JOIN p.order o WHERE o.status = 'COMPLETED' GROUP BY p.method")
    List<Object[]> findPaymentMethodBreakdown();
}
