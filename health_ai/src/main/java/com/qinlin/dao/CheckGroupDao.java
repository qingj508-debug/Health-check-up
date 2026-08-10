package com.qinlin.dao;

import com.qinlin.pojo.CheckGroup;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 检查组 DAO
 */
@Mapper
public interface CheckGroupDao {
    List<CheckGroup> findAll();
}
