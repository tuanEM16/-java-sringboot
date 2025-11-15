package com.example.demo_store.service;

import com.example.demo_store.dto.OrderDTO;

import java.util.List;

public interface OrderService {

    List<OrderDTO> getAllOrders();

    OrderDTO getOrderById(Long id);

    OrderDTO createOrder(OrderDTO dto);

    OrderDTO updateOrder(Long id, OrderDTO dto);

    void deleteOrder(Long id);

    /**
     * Tạo Order từ giỏ hàng của user hiện tại:
     * - Lấy cart theo user đang đăng nhập
     * - Tạo Order + OrderItem với status = "PENDING"
     * - Trả về OrderDTO chứa id để FE dùng làm vnp_TxnRef
     */
    OrderDTO checkoutFromCart();
}
