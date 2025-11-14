package com.example.tramanh.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.tramanh.dto.BrandDto;
import com.example.tramanh.entity.Brand;
import com.example.tramanh.exception.ResourceNotFoundException;
import com.example.tramanh.mapper.Brandmapper;
import com.example.tramanh.repository.BrandRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final BrandRepository brandRepository;
    private final Brandmapper brandMapper;

    public List<BrandDto> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(brandMapper::toDto)
                .collect(Collectors.toList());
    }

    public BrandDto getBrandById(Integer id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id " + id));
        return brandMapper.toDto(brand);
    }

    public BrandDto createBrand(BrandDto dto) {
        if (brandRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("Brand name already exists");
        }
        Brand brand = brandMapper.toEntity(dto);
        return brandMapper.toDto(brandRepository.save(brand));
    }

    public BrandDto updateBrand(Integer id, BrandDto dto) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id " + id));

        brand.setName(dto.getName());
        brand.setDescription(dto.getDescription());

        return brandMapper.toDto(brandRepository.save(brand));
    }

    public void deleteBrand(Integer id) {
        Brand brand = brandRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brand not found with id " + id));
        brandRepository.delete(brand);
    }
}
