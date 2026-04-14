package com.raynx.user.service;

import com.raynx.user.entity.User;
import java.util.List;

public interface AdminUserService {

    List<User> getAllUsers();


    List<User> getAllAgents();
}