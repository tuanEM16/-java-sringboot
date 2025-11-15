package com.example.demo_store.service;

import com.example.demo_store.dto.UserDTO;
import com.example.demo_store.dto.UserRegisterRequest;

import java.util.List;

public interface UserService {

    List<UserDTO> getAllUsers();

    UserDTO updateUser(Long id, UserDTO dto);

    void deleteUser(Long id);

    UserDTO getUserById(Long id);

    UserDTO register(UserRegisterRequest request, String rawPassword);
}