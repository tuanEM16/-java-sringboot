package com.example.demo_store.service.impl;

import com.example.demo_store.config.JwtTokenProvider;
import com.example.demo_store.entity.User;
import com.example.demo_store.repository.UserRepository;
import com.example.demo_store.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    public Map<String, Object> login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email không tồn tại"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Mật khẩu không đúng");
        }

        // ✅ Tạo Authentication giả để sinh JWT
        var auth = new org.springframework.security.authentication
                .UsernamePasswordAuthenticationToken(user.getEmail(), null, 
                    java.util.List.of(() -> "ROLE_" + user.getRole().name()));

        String token = jwtTokenProvider.generateToken(auth);

        Map<String, Object> response = new HashMap<>();
        response.put("email", user.getEmail());
        response.put("username", user.getUsername());
        response.put("role", user.getRole().name()); // ✅ chỉ trả về tên role
        response.put("token", token); // ✅ thêm token để AuthController gửi về
        return response;
    }
}

