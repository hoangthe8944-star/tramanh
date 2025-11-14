package com.example.tramanh.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.tramanh.dto.ProductDto;
import com.example.tramanh.service.ProductService;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:3000") 
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // === Thêm sản phẩm (ADMIN only) ===
    @PostMapping(consumes = {"multipart/form-data"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDto> addProduct(
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam("brandId") Integer brandId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        ProductDto dto = buildProductDto(name, price, categoryId, brandId, quantity, description, image);
        return ResponseEntity.ok(productService.addProduct(dto));
    }

   @GetMapping 
public ResponseEntity<List<ProductDto>> getAllProducts(
    @RequestParam(value = "brandId", required = false) Integer brandId, 
    @RequestParam(value = "excludeId", required = false) Integer excludeId 
) {
    if (brandId != null && excludeId != null) {
        return ResponseEntity.ok(productService.findRelatedProducts(brandId, excludeId));
    }
    return ResponseEntity.ok(productService.getAllProducts());
}

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Integer id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<ProductDto>> searchByName(@RequestParam String keyword) {
        return ResponseEntity.ok(productService.searchByName(keyword));
    }

    // === Cập nhật sản phẩm (ADMIN only) ===
    @PutMapping(value = "/{id}", consumes = {"multipart/form-data"})
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDto> updateProduct(
            @PathVariable Integer id,
            @RequestParam("name") String name,
            @RequestParam("price") Double price,
            @RequestParam("categoryId") Integer categoryId,
            @RequestParam("brandId") Integer brandId,
            @RequestParam("quantity") Integer quantity,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "image", required = false) MultipartFile image
    ) {
        ProductDto dto = buildProductDto(name, price, categoryId, brandId, quantity, description, image);
        return ResponseEntity.ok(productService.updateProduct(id, dto));
    }

    // === Xóa sản phẩm (ADMIN only) ===
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    // === Hàm private để tạo DTO và upload ảnh ===
    // Hàm buildProductDto mới
    private ProductDto buildProductDto(String name, Double price, Integer categoryId, Integer brandId, Integer quantity, String description, MultipartFile image) {
        ProductDto dto = new ProductDto();
        dto.setName(name);
        dto.setPrice(price);
        dto.setCategoryId(categoryId);
        dto.setBrandId(brandId);  
        dto.setQuantity(quantity);
        dto.setDescription(description);

        if (image != null && !image.isEmpty()) {
            try {
                String fileName = System.currentTimeMillis() + "_" + image.getOriginalFilename();
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                Path filePath = uploadDir.resolve(fileName);
                Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                dto.setImage("/uploads/" + fileName);

            } catch (IOException e) {
                throw new RuntimeException("Lỗi upload ảnh: " + e.getMessage());
            }
        }

        return dto;
    }

}
