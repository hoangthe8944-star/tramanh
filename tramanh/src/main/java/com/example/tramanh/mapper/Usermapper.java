package com.example.tramanh.mapper;

import com.example.tramanh.dto.UserDto;
import com.example.tramanh.entity.User;

public class Usermapper {

    public static UserDto toDto(User entity) {
        return new UserDto(entity.getId(), entity.getUsername(), entity.getRole());
    }

    public static User toEntity(UserDto dto) {
        User entity = new User();
        entity.setId(dto.getId());
        entity.setUsername(dto.getUsername());
        entity.setRole(dto.getRole());
        return entity;
    }
}
