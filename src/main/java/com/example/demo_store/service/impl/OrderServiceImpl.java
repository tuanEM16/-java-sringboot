package com.example.demo_store.service.impl;

import com.example.demo_store.dto.OrderDTO;
import com.example.demo_store.entity.Cart;
import com.example.demo_store.entity.CartItem;
import com.example.demo_store.entity.Order;
import com.example.demo_store.entity.OrderItem;
import com.example.demo_store.entity.Product;
import com.example.demo_store.entity.User;
import com.example.demo_store.mapper.OrderMapper;
import com.example.demo_store.repository.OrderRepository;
import com.example.demo_store.repository.ProductRepository;
import com.example.demo_store.repository.UserRepository;
import com.example.demo_store.service.CartService;
import com.example.demo_store.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final UserRepository userRepository;

    public OrderServiceImpl(OrderRepository orderRepository,
                            ProductRepository productRepository,
                            OrderMapper orderMapper,
                            CartService cartService,
                            UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

private User getCurrentUser() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || !auth.isAuthenticated()
            || "anonymousUser".equals(auth.getPrincipal())) {
        throw new RuntimeException("Bạn chưa đăng nhập");
    }

    String principal = auth.getName();
    System.out.println("Checkout - principal từ SecurityContext = " + principal);

    // Thử tìm theo username trước
    return userRepository.findByUsername(principal)
            // Nếu không có thì thử tiếp theo email
            .orElseGet(() -> userRepository.findByEmail(principal)
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy user với username/email: " + principal)
                    ));
}


    // ==================== CRUD CƠ BẢN ====================

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toDTO)
                .toList();
    }

    @Override
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return orderMapper.toDTO(order);
    }

    @Override
    public OrderDTO createOrder(OrderDTO dto) {
        Order order = orderMapper.toEntity(dto);
        order.setId(null); // để JPA tự tăng
        Order saved = orderRepository.save(order);
        return orderMapper.toDTO(saved);
    }

    @Override
    public OrderDTO updateOrder(Long id, OrderDTO dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (dto.getCustomerName() != null) {
            order.setCustomerName(dto.getCustomerName());
        }
        if (dto.getShippingAddress() != null) {
            order.setShippingAddress(dto.getShippingAddress());
        }
        if (dto.getStatus() != null) {
            order.setStatus(dto.getStatus());
        }
        if (dto.getTotalPrice() != null) {
            order.setTotalPrice(dto.getTotalPrice());
        }

        Order saved = orderRepository.save(order);
        return orderMapper.toDTO(saved);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    // ==================== CHECKOUT TỪ CART ====================

    @Override
    @Transactional
    public OrderDTO checkoutFromCart() {
        // 1. Lấy user đang đăng nhập
        User user = getCurrentUser();

        // 2. Lấy cart theo user
        Cart cart = cartService.getCartByUser(user);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống, không thể tạo đơn");
        }

        // 3. Tạo Order entity mới
        Order order = new Order();
        order.setUser(user);
        order.setCustomerName(user.getName());
        order.setShippingAddress(user.getAddress());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");

        // 4. Tạo list OrderItem từ CartItem
        double total = 0.0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem ci : cart.getItems()) {
            Product product = ci.getProduct();

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(product);
            oi.setQuantity(ci.getQuantity());

            // Product có field priceProduct (Double)
            double price = product.getPriceProduct();
            oi.setPrice(price);

            total += price * ci.getQuantity();
            orderItems.add(oi);
        }

        order.setItems(orderItems);
        order.setTotalPrice(total);

        // 5. Lưu order vào DB
        Order saved = orderRepository.save(order);

        // 6. Trả DTO về cho FE (FE lấy saved.getId() làm vnp_TxnRef)
        return orderMapper.toDTO(saved);
    }
}
