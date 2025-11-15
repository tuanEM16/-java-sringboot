package com.example.demo_store.controller;

import com.example.demo_store.dto.DashboardStats;
import com.example.demo_store.repository.CategoryRepository;
import com.example.demo_store.repository.OrderRepository;
import com.example.demo_store.repository.ProductRepository;
import com.example.demo_store.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class DashboardController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public DashboardController(ProductRepository productRepository,
                               CategoryRepository categoryRepository,
                               UserRepository userRepository,
                               OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/dashboard")
    public DashboardStats getDashboard() {
        long products = productRepository.count();
        long categories = categoryRepository.count();
        long users = userRepository.count();
        long orders = orderRepository.count();

        return new DashboardStats(products, categories, users, orders);
    }
}