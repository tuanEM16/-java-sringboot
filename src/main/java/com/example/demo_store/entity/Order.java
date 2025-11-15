package com.example.demo_store.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders") // tránh trùng reserved keyword SQL
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;

    private String shippingAddress;

    private LocalDateTime orderDate = LocalDateTime.now();

    private String status = "PENDING"; // trạng thái mặc định

    private Double totalPrice = 0.0;

    // Liên kết với User (nếu có bảng user)
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Danh sách sản phẩm trong đơn hàng
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    // ✅ Tính tổng tiền tự động
    public double getTotalAmount() {
        return items.stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();
    }

    // ✅ Cập nhật tổng tiền theo danh sách items
    public void updateTotalPrice() {
        this.totalPrice = getTotalAmount();
    }
}
