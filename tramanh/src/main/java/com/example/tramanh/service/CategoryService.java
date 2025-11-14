package com.example.tramanh.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.tramanh.dto.CategoryDto;
import com.example.tramanh.entity.Category;
import com.example.tramanh.exception.ResourceNotFoundException;
import com.example.tramanh.repository.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category getCategoryById(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }

  // 1. Cập nhật phương thức tạo mới
public Category createCategory(CategoryDto categoryDto) {
    // Chuyển đổi DTO thành Entity
    Category category = new Category();
    category.setName(categoryDto.getName());
    category.setDescription(categoryDto.getDescription());
    
    // Đảm bảo không sử dụng ID từ DTO khi tạo mới
    // category.setId(null); // ID thường tự động sinh
    
    return categoryRepository.save(category);
}

// 2. Cập nhật phương thức cập nhật
public Category updateCategory(Integer id, CategoryDto categoryDto) {
    Category existingCategory = categoryRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Category not found with id " + id));
    
    existingCategory.setName(categoryDto.getName());
    existingCategory.setDescription(categoryDto.getDescription());
    
    return categoryRepository.save(existingCategory);
}

    public void deleteCategory(Integer id) {
        Category category = getCategoryById(id);
        categoryRepository.delete(category);
    }
}
