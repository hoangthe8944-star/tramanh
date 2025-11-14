package com.example.tramanh.mapper;

import com.example.tramanh.dto.ProductDto;
import com.example.tramanh.entity.Product;

public class Productmapper {

    public static ProductDto toDto(Product product) {
        if (product == null) return null;

        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .image(product.getImage())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .brandId(product.getBrand() != null ? product.getBrand().getId() : null)       // ✅
                .brandName(product.getBrand() != null ? product.getBrand().getName() : null)   // ✅
                .build();
    }

    public static Product toEntity(ProductDto dto) {
        if (dto == null) return null;

        Product p = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice())
                .quantity(dto.getQuantity())
                .image(dto.getImage())
                .build();

        // Không set category/brand ở đây, set trong Service
        return p;
    }
}
