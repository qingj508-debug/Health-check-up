package com.qinlin.service;

import com.qinlin.pojo.User;

public interface UserService {
    public User findByUsername(String username);
}
