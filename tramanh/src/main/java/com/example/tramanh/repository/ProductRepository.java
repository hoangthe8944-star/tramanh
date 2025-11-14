package com.example.tramanh.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository; // 👈 Cần import này

import com.example.tramanh.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Tìm kiếm sản phẩm theo tên (không phân biệt hoa thường)
    List<Product> findByNameContainingIgnoreCase(String keyword);
  
    // Tìm sản phẩm theo categoryId

    List<Product> findByCategoryId(Integer categoryId);

    @Query("SELECT p FROM Product p WHERE p.brand.id = :brandId AND p.id != :excludeId")
    List<Product> findRelatedProductsByBrand(
            @Param("brandId") Integer brandId,
            @Param("excludeId") Integer excludeId,
            Pageable pageable
    );
}
