package com.example.tramanh.service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.example.tramanh.dto.ProductDto;
import com.example.tramanh.entity.Brand;
import com.example.tramanh.entity.Category;
import com.example.tramanh.entity.Product;
import com.example.tramanh.exception.ResourceNotFoundException;
import com.example.tramanh.mapper.Productmapper;
import com.example.tramanh.repository.BrandRepository;
import com.example.tramanh.repository.CategoryRepository;
import com.example.tramanh.repository.ProductRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public ProductService(ProductRepository productRepository,
            CategoryRepository categoryRepository, BrandRepository brandRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    public ProductDto addProduct(ProductDto productDto) {
        Product product = Productmapper.toEntity(productDto);
        product.setImage(productDto.getImage());

        if (productDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(productDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + productDto.getCategoryId()));
            product.setCategory(category);
        }
        if (productDto.getBrandId() != null) {
            Brand brand = brandRepository.findById(productDto.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id: " + productDto.getBrandId()));
            product.setBrand(brand);
        }

        Product saved = productRepository.save(product);
        return Productmapper.toDto(saved);
    }

    public ProductDto updateProduct(Integer id, ProductDto productDto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        existing.setName(productDto.getName());
        existing.setDescription(productDto.getDescription());
        existing.setPrice(productDto.getPrice());
        existing.setQuantity(productDto.getQuantity());

        // ✅ Chỉ set image nếu có file mới
        if (productDto.getImage() != null) {
            existing.setImage(productDto.getImage());
        }

        // Set category
        if (productDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(productDto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + productDto.getCategoryId()));
            existing.setCategory(category);
        } else {
            existing.setCategory(null);
        }

        // Set brand
        if (productDto.getBrandId() != null) {
            Brand brand = brandRepository.findById(productDto.getBrandId())
                    .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id: " + productDto.getBrandId()));
            existing.setBrand(brand);
        } else {
            existing.setBrand(null);
        }

        return Productmapper.toDto(productRepository.save(existing));
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(Productmapper::toDto)
                .collect(Collectors.toList());
    }

    public ProductDto getProductById(Integer id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return Productmapper.toDto(p);
    }

    public void deleteProduct(Integer id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    ////////////////////

    public List<ProductDto> searchByName(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(Productmapper::toDto)
                .collect(Collectors.toList());
    }

    public Product getProductEntityById(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    // 🌟 PHƯƠNG THỨC MỚI: Tìm kiếm Sản phẩm Liên quan
   public List<ProductDto> findRelatedProducts(Integer brandId, Integer excludeId) {
    if (brandId == null || excludeId == null) {
        return Collections.emptyList();
    }

    // ✅ SỬ DỤNG PHƯƠNG THỨC MỚI CÓ @Query
    List<Product> relatedProducts = productRepository.findRelatedProductsByBrand(
            brandId,
            excludeId,
            PageRequest.of(0, 4) // Giới hạn 4 sản phẩm
    );

    return relatedProducts.stream()
            .map(Productmapper::toDto)
            .collect(Collectors.toList());
}
}
