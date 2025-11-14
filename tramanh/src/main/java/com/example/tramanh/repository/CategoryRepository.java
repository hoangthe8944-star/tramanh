package com.example.tramanh.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tramanh.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}
