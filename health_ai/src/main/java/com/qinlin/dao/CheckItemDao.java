package com.qinlin.dao;

import com.qinlin.pojo.CheckItem;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 检查项 DAO
 */
@Mapper
public interface CheckItemDao {
    List<CheckItem> findAll();
}
