package com.qinlin.dao;

import com.qinlin.pojo.Setmeal;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 套餐 DAO
 */
@Mapper
public interface SetmealDao {
    List<Setmeal> findAll();
}
