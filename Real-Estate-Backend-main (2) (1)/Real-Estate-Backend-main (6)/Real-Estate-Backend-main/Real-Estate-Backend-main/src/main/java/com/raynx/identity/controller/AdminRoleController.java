package com.raynx.identity.controller;

import com.raynx.common.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/admin/roles")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminRoleController {

    @GetMapping
    public List<UserRole> getRoles() {
        return Arrays.asList(UserRole.values());
    }
}