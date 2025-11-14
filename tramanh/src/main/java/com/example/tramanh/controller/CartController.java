package com.example.tramanh.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tramanh.dto.OrderDto;
import com.example.tramanh.entity.Cart;
import com.example.tramanh.service.CartService;
import com.example.tramanh.service.OrderService;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:3000")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private OrderService orderService;

    // Lấy giỏ hàng theo user
    @GetMapping("/{userId}")
    public List<Cart> getCart(@PathVariable Integer userId) {
        return cartService.getCartByUserId(userId);
    }

    // Thêm sản phẩm vào giỏ hàng
    @PostMapping
    public Cart addToCart(@RequestBody Cart cart) {
        return cartService.addToCart(cart);
    }

    // Cập nhật số lượng sản phẩm
    @PutMapping("/{cartId}")
    public Cart updateCart(@PathVariable Integer cartId, @RequestBody Cart cart) {
        cart.setId(cartId);
        return cartService.updateCart(cart);
    }

// Cập nhật số lượng riêng
    @PutMapping("/quantity/{cartId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Integer cartId, @RequestBody Map<String, Integer> body) {
        try {
            int quantity = body.get("quantity");
            Cart updatedCart = cartService.updateQuantity(cartId, quantity);
            return ResponseEntity.ok(updatedCart);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Cập nhật số lượng thất bại"));
        }
    }

    // Xóa sản phẩm khỏi giỏ hàng
    @DeleteMapping("/{cartId}")
    public boolean removeFromCart(@PathVariable Integer cartId) {
        return cartService.removeFromCart(cartId);
    }

    // Checkout
    @PostMapping("/checkout/{userId}")
    public Map<String, Object> checkout(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            OrderDto orderDto = orderService.checkoutCart(userId);
            response.put("success", true);
            response.put("message", "Đặt hàng thành công");
            response.put("order", orderDto);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<?> clearCart(@PathVariable Integer userId) {
        try {
            cartService.clearCart(userId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa toàn bộ giỏ hàng"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Xóa giỏ hàng thất bại"));
        }
    }
}
