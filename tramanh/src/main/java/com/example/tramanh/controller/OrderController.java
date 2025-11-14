package com.example.tramanh.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tramanh.dto.OrderDetailDto;
import com.example.tramanh.dto.OrderDto;
import com.example.tramanh.entity.Order;
import com.example.tramanh.entity.OrderDetail;
import com.example.tramanh.repository.OrderDetailRepository;
import com.example.tramanh.repository.OrderRepository;
import com.example.tramanh.service.OrderService;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    // 1️⃣ Lấy tất cả đơn hàng (admin)
    @GetMapping
    public List<OrderDto> getAllOrders() {
        return orderRepository.findAll().stream().map(order -> {
            OrderDto dto = new OrderDto();
            dto.setId(order.getId());
            dto.setUserId(order.getUserId());
            dto.setTotalAmount(order.getTotalAmount());

            List<OrderDetailDto> details = orderDetailRepository.findByOrder_Id(order.getId())
                    .stream()
                    .map(d -> new OrderDetailDto(
                    d.getProduct().getId(),
                    d.getProduct().getName(),
                    d.getPrice(),
                    d.getQuantity()
            ))
                    .collect(Collectors.toList());
            dto.setOrderDetails(details);

            return dto;
        }).collect(Collectors.toList());
    }

    // 2️⃣ Lấy đơn hàng theo id
    @GetMapping("/{orderId}")
    public OrderDto getOrderById(@PathVariable Integer orderId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return null;
        }

        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setUserId(order.getUserId());
        dto.setTotalAmount(order.getTotalAmount());

        List<OrderDetailDto> details = orderDetailRepository.findByOrder_Id(order.getId())
                .stream()
                .map(d -> new OrderDetailDto(
                d.getProduct().getId(),
                d.getProduct().getName(),
                d.getPrice(),
                d.getQuantity()
        ))
                .collect(Collectors.toList());
        dto.setOrderDetails(details);

        return dto;
    }

    // 3️⃣ Lấy đơn hàng theo user
    @GetMapping("/user/{userId}")
    public List<OrderDto> getOrdersByUser(@PathVariable Integer userId) {
        return orderRepository.findByUserId(userId).stream().map(order -> {
            OrderDto dto = new OrderDto();
            dto.setId(order.getId());
            dto.setUserId(order.getUserId());
            dto.setTotalAmount(order.getTotalAmount());

            List<OrderDetailDto> details = orderDetailRepository.findByOrder_Id(order.getId())
                    .stream()
                    .map(d -> new OrderDetailDto(
                    d.getProduct().getId(),
                    d.getProduct().getName(),
                    d.getPrice(),
                    d.getQuantity()
            ))
                    .collect(Collectors.toList());
            dto.setOrderDetails(details);

            return dto;
        }).collect(Collectors.toList());
    }

    // 4️⃣ Lấy chi tiết đơn hàng riêng
    @GetMapping("/{orderId}/details")
    public List<OrderDetailDto> getOrderDetails(@PathVariable Integer orderId) {
        List<OrderDetail> details = orderDetailRepository.findByOrder_Id(orderId);
        return details.stream()
                .map(d -> new OrderDetailDto(
                d.getProduct().getId(),
                d.getProduct().getName(),
                d.getPrice(),
                d.getQuantity()
        ))
                .collect(Collectors.toList());
    }

     @Autowired
    private OrderService orderService; // <-- inject instance non-static

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Integer id) {
        try {
            orderService.deleteOrder(id); // ✅ gọi qua instance
            return ResponseEntity.ok(Map.of("success", true, "message", "Đã xóa đơn hàng"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", e.getMessage()));
        }
    }

}
