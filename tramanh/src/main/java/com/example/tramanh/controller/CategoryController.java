package com.example.tramanh.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tramanh.dto.CategoryDto;
import com.example.tramanh.entity.Category;
import com.example.tramanh.service.CategoryService;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:3000") 
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // === Lấy tất cả category (USER & ADMIN) ===
    @GetMapping
    public List<CategoryDto> getAllCategories() {
        return categoryService.getAllCategories()
                .stream()
                .map(c -> new CategoryDto(c.getId(), c.getName()))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public Category getCategoryById(@PathVariable Integer id) {
        return categoryService.getCategoryById(id);
    }

    // === Thêm category (ADMIN only) ===
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    // THAY THẾ 'Category' BẰNG 'CategoryDto'
    public CategoryDto createCategory(@RequestBody CategoryDto categoryDto) {
        // Gọi Service và chuyển đổi DTO sang Entity trong Service Layer
        Category createdCategory = categoryService.createCategory(categoryDto);

        // Trả về DTO hoàn chỉnh
        return new CategoryDto(createdCategory.getId(), createdCategory.getName(), createdCategory.getDescription());
    }

    // === Cập nhật category (ADMIN only) ===
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    // THAY THẾ 'Category' BẰNG 'CategoryDto'
    public CategoryDto updateCategory(@PathVariable Integer id, @RequestBody CategoryDto categoryDto) {
        // Gọi Service và truyền cả ID và DTO
        Category updatedCategory = categoryService.updateCategory(id, categoryDto);

        // Trả về DTO hoàn chỉnh
        return new CategoryDto(updatedCategory.getId(), updatedCategory.getName(), updatedCategory.getDescription());
    }

    // === Xóa category (ADMIN only) ===
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCategory(@PathVariable Integer id) {
        categoryService.deleteCategory(id);
    }
}
