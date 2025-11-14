package com.example.tramanh.mapper;

import org.springframework.stereotype.Component;

import com.example.tramanh.dto.BrandDto;
import com.example.tramanh.entity.Brand;

@Component
public class Brandmapper {

    public BrandDto toDto(Brand brand) {
        if (brand == null) return null;
        return BrandDto.builder()
                .id(brand.getId())
                .name(brand.getName())
                .description(brand.getDescription())
                .build();
    }

    public Brand toEntity(BrandDto dto) {
        if (dto == null) return null;
        return Brand.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
    }
}
