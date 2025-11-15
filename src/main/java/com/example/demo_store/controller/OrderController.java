package com.example.demo_store.controller;

import com.example.demo_store.dto.OrderDTO;
import com.example.demo_store.service.CartService;
import com.example.demo_store.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:3000")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService,
                           CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }


    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        try {
            OrderDTO dto = orderService.getOrderById(id);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderDTO dto) {
        try {
            OrderDTO created = orderService.createOrder(dto);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrder(@PathVariable Long id, @RequestBody OrderDTO dto) {
        try {
            OrderDTO updated = orderService.updateOrder(id, dto);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok().build();
    }


    @PostMapping("/checkout")
    public ResponseEntity<?> checkout() {
        try {
            OrderDTO orderDTO = orderService.checkoutFromCart();
            return ResponseEntity.ok(orderDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("Lỗi server khi checkout: " + e.getMessage());
        }
    }


    @PostMapping("/{orderId}/pay")
    public ResponseEntity<?> processPayment(
            @PathVariable Long orderId,
            @RequestParam("vnp_ResponseCode") String vnpResponseCode
    ) {
        try {
            OrderDTO orderDTO;
            try {
                orderDTO = orderService.getOrderById(orderId);
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body("Order không tồn tại");
            }

            if ("00".equals(vnpResponseCode)) {
                orderDTO.setStatus("PAID");
                orderService.updateOrder(orderId, orderDTO);

                if (orderDTO.getUser() != null) {
                    try {
                        cartService.clearCart(orderDTO.getUser());
                    } catch (Exception e) {
                        System.err.println("Lỗi khi clearCart: " + e.getMessage());
                    }
                }
            } else {
                orderDTO.setStatus("FAILED");
                orderService.updateOrder(orderId, orderDTO);
            }

            return ResponseEntity.ok(orderDTO);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body("Lỗi khi xử lý đơn hàng: " + e.getMessage());
        }
    }
}
