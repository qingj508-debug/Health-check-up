package com.qinlin.dao;

import com.qinlin.pojo.Role;

import java.util.Set;

public interface RoleDao {
    public Set<Role> findByUserId(int id);
}
