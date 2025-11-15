package com.example.demo_store.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.hateoas.RepresentationModel;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ProductDTO extends RepresentationModel<ProductDTO> {

    private Long id;
    private String nameProduct;
    private String descriptionProduct;
    private Double priceProduct;
    private int quantity;
    private String imageUrl;

    // 🔹 Brand sử dụng id + name
    private Long brandId;
    private String brandName;

    private List<Long> orderIds;
    private CategoryDTO category;
}
