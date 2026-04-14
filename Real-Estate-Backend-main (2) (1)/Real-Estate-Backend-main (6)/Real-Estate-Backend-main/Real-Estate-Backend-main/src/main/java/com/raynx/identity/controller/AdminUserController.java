package com.raynx.identity.controller;

import com.raynx.identity.dto.RegisterRequest;
import com.raynx.user.entity.User;
import com.raynx.identity.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminUserController {

    private final AdminUserService adminUserService;

    // CREATE USER
    @PostMapping
    public String createUser(@Valid  @RequestBody RegisterRequest request) {
        adminUserService.createUserBySuperAdmin(request);
        return "User created successfully";
    }

//    // GET ALL USERS
//    @GetMapping
//    public List<User> getAllUsers() {
//        return adminUserService.getAllUsers();
//    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return adminUserService.getUserById(id);
    }

    // UPDATE USER STATUS
    @PutMapping("/{id}/status")
    public String updateUserStatus(@PathVariable Long id,
                                   @RequestParam boolean active) {

        adminUserService.updateUserStatus(id, active);
        return "User status updated";
    }
}