package com.example.demo_store.service.impl;

import com.example.demo_store.dto.UserDTO;
import com.example.demo_store.dto.UserRegisterRequest;
import com.example.demo_store.entity.Role;
import com.example.demo_store.entity.User;
import com.example.demo_store.mapper.UserMapper;
import com.example.demo_store.repository.UserRepository;
import com.example.demo_store.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDTO register(UserRegisterRequest request, String rawPassword) {
        // ✅ Kiểm tra email đã tồn tại
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã được sử dụng!");
        }

        // ✅ Kiểm tra username đã tồn tại (nếu có nhập)
        if (request.getUsername() != null && !request.getUsername().isBlank() &&
                userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại!");
        }

        // ✅ Mã hoá mật khẩu
        String encodedPassword = passwordEncoder.encode(rawPassword);

        // ✅ Dùng mapper để tạo User entity
        User user = userMapper.toEntity(request, encodedPassword);

        // ✅ Nếu chưa có username, gán = email
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            user.setUsername(request.getEmail());
        }

        // ✅ Nếu chưa có role, mặc định là ROLE_USER
        if (user.getRole() == null) {
            user.setRole(Role.ROLE_USER);
        }

        // ✅ Lưu DB
        User saved = userRepository.save(user);

        return userMapper.toDTO(saved);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toDTO)
                .collect(Collectors.toList());
    }

@Override
public UserDTO updateUser(Long id, UserDTO dto) {
    User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));

    if (dto.getUsername() != null && !dto.getUsername().isBlank()) user.setUsername(dto.getUsername());
    if (dto.getEmail() != null && !dto.getEmail().isBlank()) user.setEmail(dto.getEmail());
    if (dto.getName() != null) user.setName(dto.getName());
    if (dto.getAddress() != null) user.setAddress(dto.getAddress());
    if (dto.getPhoneNumber() != null) user.setPhoneNumber(dto.getPhoneNumber());
// Thay thế:
if (dto.getUsername() != null && !dto.getUsername().isBlank())
// Bằng:
if (dto.getUsername() != null && !dto.getUsername().trim().isEmpty())
    if (dto.getRole() != null) user.setRole(dto.getRole());

    User updated = userRepository.save(user);
    return userMapper.toDTO(updated);
}


    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
        return userMapper.toDTO(user);
    }
}
