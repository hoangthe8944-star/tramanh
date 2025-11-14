package com.example.tramanh.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.tramanh.dto.OrderDetailDto;
import com.example.tramanh.dto.OrderDto;
import com.example.tramanh.entity.Cart;
import com.example.tramanh.entity.Order;
import com.example.tramanh.entity.OrderDetail;
import com.example.tramanh.entity.Product;
import com.example.tramanh.repository.CartRepository;
import com.example.tramanh.repository.OrderDetailRepository;
import com.example.tramanh.repository.OrderRepository;
import com.example.tramanh.repository.ProductRepository;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public OrderDto checkoutCart(Integer userId) {
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống");
        }

        //  Tạo order
        Order order = new Order();
        order.setUserId(userId);
        order.setCreatedAt(LocalDateTime.now());
        order = orderRepository.save(order);

        double totalAmount = 0;
        List<OrderDetailDto> detailDtos = new ArrayList<>();
        List<OrderDetail> orderDetails = new ArrayList<>();

        //  Tạo chi tiết order
        for (Cart cart : cartItems) {
            Product product = productRepository.findById(cart.getProductId())
                    .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại: id=" + cart.getProductId()));

            // Fix null quantity
            int productQty = product.getQuantity() != null ? product.getQuantity() : 0;
            if (productQty < cart.getQuantity()) {
                throw new RuntimeException("Sản phẩm " + product.getName() + " không đủ số lượng");
            }

            // Giảm số lượng sản phẩm
            product.setQuantity(productQty - cart.getQuantity());
            productRepository.save(product);

            // Tạo OrderDetail
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setPrice(product.getPrice());
            detail.setQuantity(cart.getQuantity());
            orderDetailRepository.save(detail);

            orderDetails.add(detail);

            totalAmount += product.getPrice() * cart.getQuantity();

            detailDtos.add(new OrderDetailDto(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    cart.getQuantity()
            ));
        }

        //  Cập nhật tổng tiền và chi tiết order
        order.setTotalAmount(totalAmount);
        order.setOrderDetails(orderDetails);
        orderRepository.save(order);

        //  Xóa giỏ hàng
        cartRepository.deleteAll(cartItems);

        //  Trả về OrderDto
        OrderDto orderDto = new OrderDto();
        orderDto.setId(order.getId());
        orderDto.setUserId(order.getUserId());
        orderDto.setTotalAmount(totalAmount);
        orderDto.setOrderDetails(detailDtos);

        return orderDto;
    }

    @Transactional
    public void deleteOrder(Integer orderId) {
        // Lấy order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        // Xóa chi tiết order trước (nếu có quan hệ cascade thì có thể bỏ bước này)
        List<OrderDetail> details = order.getOrderDetails();
        if (details != null && !details.isEmpty()) {
            orderDetailRepository.deleteAll(details);
        }

        // Xóa order
        orderRepository.delete(order);
    }
}
