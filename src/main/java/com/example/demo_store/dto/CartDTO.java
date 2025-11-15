package com.example.demo_store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Long id;                     // id của Cart
    private List<CartItemDTO> items;     // danh sách item
    private double total;                // tổng tiền
}
