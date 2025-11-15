package com.example.demo_store.mapper;

import com.example.demo_store.dto.BrandDTO;
import com.example.demo_store.entity.Brand;
import org.springframework.stereotype.Component;

@Component
public class BrandMapper {

    public Brand toEntity(BrandDTO dto) {
        if (dto == null) return null;
        Brand brand = new Brand();
        brand.setId(dto.getId());
        brand.setName(dto.getName());
        return brand;
    }

    public BrandDTO toDTO(Brand brand) {
        if (brand == null) return null;
        BrandDTO dto = new BrandDTO();
        dto.setId(brand.getId());
        dto.setName(brand.getName());
        return dto;
    }
}
