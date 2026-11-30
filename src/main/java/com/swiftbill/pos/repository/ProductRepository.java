package com.swiftbill.pos.repository;

import com.swiftbill.pos.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(:search IS NULL OR :search = '' OR " +
           " LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           " LOWER(p.barcode) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:category IS NULL OR :category = '' OR LOWER(p.category) = LOWER(:category))")
    List<Product> searchProducts(@Param("search") String search, @Param("category") String category);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.stock <= 5 ORDER BY p.stock ASC")
    List<Product> findLowStockProducts();

    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.active = true ORDER BY p.category")
    List<String> findDistinctCategories();

    Optional<Product> findBySkuAndActiveTrue(String sku);
    Optional<Product> findByBarcodeAndActiveTrue(String barcode);
    boolean existsBySku(String sku);

    @Modifying
    @Query("UPDATE Product p SET p.active = false WHERE LOWER(p.category) = LOWER(:category) AND p.active = true")
    int deactivateByCategory(@Param("category") String category);

    List<Product> findAllByActiveTrue();
}
