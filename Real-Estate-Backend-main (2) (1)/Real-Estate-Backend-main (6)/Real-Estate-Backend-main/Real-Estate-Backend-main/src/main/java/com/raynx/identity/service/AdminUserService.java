package com.raynx.identity.service;

import com.raynx.identity.dto.RegisterRequest;
import com.raynx.user.entity.User;

import java.util.List;

public interface AdminUserService {

    void createUserBySuperAdmin(RegisterRequest request);

    List<User> getAllUsers();

    User getUserById(Long id);

    void updateUserStatus(Long id, boolean active);
}