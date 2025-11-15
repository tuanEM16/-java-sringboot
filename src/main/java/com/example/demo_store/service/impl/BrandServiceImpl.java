package com.example.demo_store.service.impl;

import com.example.demo_store.dto.BrandDTO;
import com.example.demo_store.entity.Brand;
import com.example.demo_store.exception.ResourceNotFoundException;
import com.example.demo_store.mapper.BrandMapper;
import com.example.demo_store.repository.BrandRepository;
import com.example.demo_store.service.BrandService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final BrandMapper brandMapper;

    public BrandServiceImpl(BrandRepository brandRepository, BrandMapper brandMapper) {
        this.brandRepository = brandRepository;
        this.brandMapper = brandMapper;
    }

    @Override
    public BrandDTO createBrand(BrandDTO dto) {
        Brand brand = brandMapper.toEntity(dto);
        return brandMapper.toDTO(brandRepository.save(brand));
    }

    @Override
    public BrandDTO updateBrand(Long id, BrandDTO dto) {
        Brand existing = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand with ID " + id + " not found"));
        existing.setName(dto.getName());
        return brandMapper.toDTO(brandRepository.save(existing));
    }

    @Override
    public void deleteBrand(Long id) {
        if (!brandRepository.existsById(id))
            throw new ResourceNotFoundException("Brand with ID " + id + " not found");
        brandRepository.deleteById(id);
    }

    @Override
    public BrandDTO getBrandById(Long id) {
        return brandRepository.findById(id)
                .map(brandMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Brand with ID " + id + " not found"));
    }

    @Override
    public List<BrandDTO> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(brandMapper::toDTO)
                .collect(Collectors.toList());
    }
}
