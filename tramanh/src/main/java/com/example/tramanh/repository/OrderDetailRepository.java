package com.example.tramanh.repository;

import com.example.tramanh.entity.OrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Integer> {

    // 🔹 Lấy chi tiết đơn hàng theo order.id
    List<OrderDetail> findByOrder_Id(Integer orderId);

}
