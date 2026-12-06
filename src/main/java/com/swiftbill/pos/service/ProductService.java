package com.swiftbill.pos.service;

import com.swiftbill.pos.dto.ProductRequest;
import com.swiftbill.pos.exception.AppException;
import com.swiftbill.pos.model.Product;
import com.swiftbill.pos.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public List<Product> getProducts(String search, String category, boolean lowStock) {
        if (lowStock) {
            return productRepository.findLowStockProducts();
        }
        String cleanSearch = (search == null) ? "" : search.trim();
        String cleanCategory = (category == null) ? "" : category.trim();
        return productRepository.searchProducts(cleanSearch, cleanCategory);
    }

    public List<String> getCategories() {
        return productRepository.findDistinctCategories();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Product not found with ID: " + id));
    }

    private String blankToNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    @Transactional
    public Product createProduct(ProductRequest request) {
        Product product = Product.builder()
                .name(request.getName())
                .sku(blankToNull(request.getSku()))
                .barcode(blankToNull(request.getBarcode()))
                .category(request.getCategory())
                .price(request.getPrice())
                .stock(request.getStock())
                .description(request.getDescription())
                .imageUrl(blankToNull(request.getImageUrl()))
                .active(true)
                .build();
        return productRepository.save(product);
    }

    @Transactional
    public Product updateProduct(Long id, ProductRequest request) {
        Product product = getProductById(id);
        product.setName(request.getName());
        if (request.getSku() != null) product.setSku(blankToNull(request.getSku()));
        if (request.getBarcode() != null) product.setBarcode(blankToNull(request.getBarcode()));
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getImageUrl() != null) product.setImageUrl(request.getImageUrl().trim());
        return productRepository.save(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        product.setActive(false); // soft delete
        productRepository.save(product);
    }

    @Transactional
    public Product restockProduct(Long id, int quantity) {
        Product product = getProductById(id);
        product.setStock(product.getStock() + quantity);
        return productRepository.save(product);
    }
}
