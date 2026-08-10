package com.qinlin.dao;

import com.qinlin.pojo.User;

public interface UserDao {
    public User findByUsername(String username);
}
