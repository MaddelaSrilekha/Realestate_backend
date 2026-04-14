package com.raynx.user.service.serviceimpl;

import com.raynx.common.enums.UserRole;
import com.raynx.user.entity.User;
import com.raynx.user.repository.UserRepository;
import com.raynx.user.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserManagementServiceImpl implements AdminUserService {

    private final UserRepository userRepository;

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public List<User> getAllAgents() {
        return userRepository.findByRole(UserRole.AGENT);
    }
}