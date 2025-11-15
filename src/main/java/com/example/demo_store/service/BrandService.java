package com.example.demo_store.service;

import com.example.demo_store.dto.BrandDTO;

import java.util.List;

public interface BrandService {
    BrandDTO createBrand(BrandDTO dto);
    BrandDTO updateBrand(Long id, BrandDTO dto);
    void deleteBrand(Long id);
    BrandDTO getBrandById(Long id);
    List<BrandDTO> getAllBrands();
}
