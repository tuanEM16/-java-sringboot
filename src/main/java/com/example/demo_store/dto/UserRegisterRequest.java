package com.example.demo_store.dto;

import com.example.demo_store.entity.Role;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserRegisterRequest {
    private String username;
    private String password;
    private String email;
    private String name;
    private String address;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private Role role;
}
