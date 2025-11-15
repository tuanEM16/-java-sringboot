package com.example.demo_store.dto;

import com.example.demo_store.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private String customerName;
    private String shippingAddress;
    private LocalDateTime orderDate;
    private String status;
    private Double totalPrice;
    private User user; // để frontend hiển thị thông tin khách hàng
    private List<OrderItemDTO> items;
}
