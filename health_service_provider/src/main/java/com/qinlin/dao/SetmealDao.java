package com.qinlin.dao;

import com.github.pagehelper.Page;
import com.qinlin.pojo.Setmeal;

import java.util.List;
import java.util.Map;
public interface SetmealDao {
    public void add(Setmeal setmeal);
    public void setSetmealAndCheckGroup(Map<String, Integer> map);
    public Page<Setmeal> selectByCondition(String queryString);
    void edit(Setmeal setmeal);
    public List<Setmeal> findAll();
    public Setmeal findById(int id);
    void deleteAssociation(Integer id);
    List<Integer> findCheckGroupIdsBySetmealId(Integer id);
    long findOrderCountBySetmealId(Integer id);
    void deleteById(Integer id);
    /** 套餐总数 */
    Integer findSetmealTotalCount();
}