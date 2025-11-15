package com.example.demo_store.controller;

import com.example.demo_store.dto.UserDTO;
import com.example.demo_store.dto.UserRegisterRequest;
import com.example.demo_store.entity.Role;
import com.example.demo_store.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/register-admin")
    public ResponseEntity<UserDTO> registerAdmin(@RequestBody UserRegisterRequest request) {
        request.setRole(Role.ROLE_ADMIN);
        return ResponseEntity.ok(userService.register(request, request.getPassword()));
    }

@PostMapping("/register")
public ResponseEntity<UserDTO> registerUser(@RequestBody UserRegisterRequest request) {
    if (request.getRole() == null) {
        request.setRole(Role.ROLE_USER);
    }
    return ResponseEntity.ok(userService.register(request, request.getPassword()));
}

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAll() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

// Thay vì "/users/{id}", chỉ để "/{id}"
@PutMapping("/{id}")
public ResponseEntity<UserDTO> update(@PathVariable Long id, @RequestBody UserDTO dto) {
    return ResponseEntity.ok(userService.updateUser(id, dto));
}




    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long id) {
        UserDTO dto = userService.getUserById(id);
        return ResponseEntity.ok(dto);
    }
}

