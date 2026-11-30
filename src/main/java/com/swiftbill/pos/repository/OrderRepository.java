package com.swiftbill.pos.repository;

import com.swiftbill.pos.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE " +
           "(:search IS NULL OR :search = '' OR " +
           " LOWER(o.invoiceNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(o.cashierName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(COALESCE(o.customerPhone, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY o.createdAt DESC")
    List<Order> searchOrders(@Param("search") String search);

    Optional<Order> findByInvoiceNumber(String invoiceNumber);

    // Use string literal for enum in JPQL (H2-compatible)
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createdAt >= :startOfDay AND o.status = 'COMPLETED'")
    Long countTodayOrders(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.createdAt >= :startOfDay AND o.status = 'COMPLETED'")
    BigDecimal sumTodayRevenue(@Param("startOfDay") LocalDateTime startOfDay);

    @Query("SELECT o.invoiceNumber FROM Order o ORDER BY o.createdAt DESC")
    List<String> findAllInvoiceNumbers();
}
