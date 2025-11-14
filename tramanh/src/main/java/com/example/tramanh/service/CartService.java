package com.example.tramanh.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.tramanh.entity.Cart;
import com.example.tramanh.repository.CartRepository;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    // Lấy giỏ hàng theo user
    public List<Cart> getCartByUserId(Integer userId) {
        return cartRepository.findByUserId(userId);
    }

    // Thêm vào giỏ
     public Cart addToCart(Cart cart) {
        // Nếu đã có sản phẩm trong giỏ thì cộng số lượng
        List<Cart> userCart = cartRepository.findByUserId(cart.getUserId());
        for (Cart c : userCart) {
            if (c.getProductId().equals(cart.getProductId())) {
                c.setQuantity(c.getQuantity() + cart.getQuantity());
                return cartRepository.save(c);
            }
        }
        return cartRepository.save(cart);
    }

    // Cập nhật giỏ
    public Cart updateCart(Cart cart) {
        return cartRepository.save(cart);
    }
public Cart updateQuantity(Integer cartId, int quantity) {
    Cart cart = cartRepository.findById(cartId)
        .orElseThrow(() -> new RuntimeException("Cart item not found"));
    cart.setQuantity(quantity);
    return cartRepository.save(cart);
}

    // Xóa theo cartId
    public boolean removeFromCart(Integer cartId) {
        if(cartRepository.existsById(cartId)) {
            cartRepository.deleteById(cartId);
            return true;
        }
        return false;
    }

    public void clearCart(Integer userId) {
        List<Cart> carts = cartRepository.findByUserId(userId);
        if(!carts.isEmpty()) {
            cartRepository.deleteAll(carts);
        }
    }
}
