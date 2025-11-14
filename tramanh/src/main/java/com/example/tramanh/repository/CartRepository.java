package com.example.tramanh.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.tramanh.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Integer> {
    List<Cart> findByUserId(Integer userId);
    void deleteByUserId(Integer userId);
}
