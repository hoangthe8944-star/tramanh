package com.example.tramanh.controller;

import java.util.List;
import java.util.stream.Collectors; // ✅ Cần cho việc mapping

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.tramanh.dto.UserDto;
import com.example.tramanh.entity.User; // ✅ Cần Entity User
import com.example.tramanh.service.UserService; // ✅ Cần UserService

@RestController
@RequestMapping("/api/users")
public class UserController {

    // Dependency Injection (DI) qua Constructor
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Phương thức xử lý GET /api/users
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')") // Thường cần quyền truy cập Admin
    public List<UserDto> getAllUsers() {

        // 1. Lấy danh sách Entity (User) từ Service
        List<User> users = userService.getAllUsers();

        // 2. ✅ Ánh xạ (map) List<User> sang List<UserDto>
        // Lỗi biên dịch của bạn được sửa ở đây.
        return users.stream()
                .map(user -> new UserDto(
                user.getId(),
                user.getUsername(), // Giả sử Entity User có getUsername()
                user.getRole() // Giả sử Entity User có getRole()
        ))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto getUserById(@PathVariable Long id) { 
        User user = userService.getUserById(id); 

        return new UserDto(user.getId(), user.getUsername(), user.getRole());
    }


    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto createUser(@RequestBody UserDto userDto) {
        // Logic thêm User (cần xử lý mã hóa mật khẩu trong Service)
        User newUser = userService.createUser(userDto);
        // Trả về DTO của user mới tạo
        return new UserDto(newUser.getId(), newUser.getUsername(), newUser.getRole());
    }

    // 4. ✍️ PUT /api/users/{id} (Cập nhật)
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserDto updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        // Logic cập nhật User
        User updatedUser = userService.updateUser(id, userDto);
        // Trả về DTO của user đã cập nhật
        return new UserDto(updatedUser.getId(), updatedUser.getUsername(),  updatedUser.getRole());
    }

    // 5. 🗑️ DELETE /api/users/{id} (Xóa)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        // Trả về mã 204 No Content khi xóa thành công
        return ResponseEntity.noContent().build();
    }
}
