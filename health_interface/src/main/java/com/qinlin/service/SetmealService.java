package com.qinlin.service;

import com.qinlin.entity.PageResult;
import com.qinlin.pojo.Setmeal;

import java.util.List;

public interface SetmealService {
    public void add(Setmeal setmeal, Integer[] checkgroupIds);
    public PageResult pageQuery(Integer currentPage, Integer pageSize, String queryString);
    public void edit(Setmeal setmeal, Integer[] checkgroupIds);
    public List<Setmeal> findAll();
    public Setmeal findById(int id);
    public List<Integer> findCheckGroupIdsBySetmealId(Integer id);
    public void delete(Integer id);
}
