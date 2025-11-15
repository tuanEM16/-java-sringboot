package com.example.demo_store.mapper;

import com.example.demo_store.dto.OrderDTO;
import com.example.demo_store.dto.OrderItemDTO;
import com.example.demo_store.entity.Order;
import com.example.demo_store.entity.OrderItem;
import com.example.demo_store.entity.Product;
import com.example.demo_store.repository.ProductRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    private final ProductRepository productRepository;

    public OrderMapper(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ✅ Chuyển từ DTO sang Entity (khi tạo / cập nhật)
    public Order toEntity(OrderDTO dto) {
        Order order = new Order();
        order.setId(dto.getId());
        order.setCustomerName(dto.getCustomerName());
        order.setShippingAddress(dto.getShippingAddress());
        order.setOrderDate(dto.getOrderDate());
        order.setStatus(dto.getStatus());
        order.setTotalPrice(dto.getTotalPrice());
        order.setUser(dto.getUser()); // nếu có ánh xạ User trực tiếp

        // Ánh xạ danh sách sản phẩm trong đơn hàng
        List<OrderItem> items = dto.getItems().stream().map(itemDto -> {
            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found with ID: " + itemDto.getProductId()));

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemDto.getQuantity());
            item.setPrice(product.getPriceProduct());
            item.setOrder(order);
            return item;
        }).collect(Collectors.toList());

        order.setItems(items);
        return order;
    }

    // ✅ Chuyển từ Entity sang DTO (trả về frontend)
    public OrderDTO toDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setCustomerName(order.getCustomerName());
        dto.setShippingAddress(order.getShippingAddress());
        dto.setOrderDate(order.getOrderDate());
        dto.setStatus(order.getStatus());
        dto.setTotalPrice(order.getTotalPrice());
        dto.setUser(order.getUser()); // để hiển thị tên khách hàng

        // Thông tin chi tiết từng sản phẩm trong đơn
        List<OrderItemDTO> items = order.getItems().stream()
                .map(item -> new OrderItemDTO(
                        item.getProduct().getId(),
                        item.getProduct().getNameProduct(),
                        item.getPrice(),
                        item.getQuantity()
                ))
                .collect(Collectors.toList());

        dto.setItems(items);
        return dto;
    }

    // ✅ Chuyển danh sách Entity sang danh sách DTO
    public List<OrderDTO> toDTOList(List<Order> orders) {
        return orders.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
