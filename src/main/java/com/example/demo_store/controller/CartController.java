package com.example.demo_store.controller;

import com.example.demo_store.dto.CartItemDTO;
import com.example.demo_store.entity.Cart;
import com.example.demo_store.entity.User;
import com.example.demo_store.mapper.CartItemMapper;
import com.example.demo_store.repository.UserRepository;
import com.example.demo_store.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;
    private final CartItemMapper cartItemMapper;

    public CartController(
            CartService cartService,
            UserRepository userRepository,
            CartItemMapper cartItemMapper
    ) {
        this.cartService = cartService;
        this.userRepository = userRepository;
        this.cartItemMapper = cartItemMapper;
    }

    private User getCurrentUser(UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("Unauthenticated");
        }

        String principal = userDetails.getUsername();
        System.out.println("Current principal: " + principal);

        return userRepository.findByEmail(principal)
                .orElseGet(() -> userRepository.findByUsername(principal)
                        .orElseThrow(() -> new RuntimeException("User not found: " + principal)));
    }

    @GetMapping
    public ResponseEntity<List<CartItemDTO>> getCartItems(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        Cart cart = cartService.getCartByUser(user);

        List<CartItemDTO> items = cart.getItems().stream()
                .map(cartItemMapper::toDTO)
                .toList();

        return ResponseEntity.ok(items);
    }

    @PostMapping("/add")
    public ResponseEntity<Cart> addToCart(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam Long productId,
            @RequestParam int quantity) {

        User user = getCurrentUser(userDetails);
        Cart cart = cartService.addItemToCart(user, productId, quantity);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<Void> removeItem(@PathVariable Long cartItemId) {
        cartService.removeItemFromCart(cartItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal UserDetails userDetails) {
        User user = getCurrentUser(userDetails);
        cartService.clearCart(user);
        return ResponseEntity.noContent().build();
    }
}
