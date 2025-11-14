package com.example.tramanh.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(length = 255)
    private String image;

    @Column(length = 1000)
    private String description;

    private Double price;
    @Column(nullable = false)
    private Integer quantity;

    // Nhiều sản phẩm có thể thuộc về 1 danh mục
    @ManyToOne
    @JoinColumn(name = "category_id")

    private Category category;
  
    @ManyToOne
    @JoinColumn(name = "brand_id")

    private Brand brand;

}
