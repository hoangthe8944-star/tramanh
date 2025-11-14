package com.example.tramanh.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private Long id;
    private String username;
     private String password;
    private String role;
    
         public UserDto(Long id, String username, String role) {
            this.id = id;
            this.username = username;
            this.role = role;
    }
}
