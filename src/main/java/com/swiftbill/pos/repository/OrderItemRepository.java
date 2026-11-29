package com.swiftbill.pos.repository;

import com.swiftbill.pos.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT oi.productId, oi.productName, SUM(oi.quantity), SUM(oi.lineTotal) " +
           "FROM OrderItem oi JOIN oi.order o WHERE o.status = 'COMPLETED' " +
           "GROUP BY oi.productId, oi.productName ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> findTopSellingProducts();
}
