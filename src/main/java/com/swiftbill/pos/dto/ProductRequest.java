package com.swiftbill.pos.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ProductRequest {
    private String name;
    private String sku;
    private String barcode;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private String description;
    private String imageUrl;
}
