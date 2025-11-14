package com.example.tramanh.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CartDto {
    private Integer id;
    private Integer productId;
    private Integer quantity;
    private Integer userId;

    // Thông tin hiển thị
    private String name;
    private Double price;
    private String image;
}
