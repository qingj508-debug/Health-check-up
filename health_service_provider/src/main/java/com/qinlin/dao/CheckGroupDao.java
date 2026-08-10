package com.qinlin.dao;

import com.github.pagehelper.Page;
import com.qinlin.pojo.CheckGroup;

import java.util.List;
import java.util.Map;

public interface CheckGroupDao {
    void add(CheckGroup checkGroup);
    void setCheckGroupAndCheckItem(Map map);
    public Page<CheckGroup> selectByCondition(String queryString);
    CheckGroup findById(Integer id);
    void edit(CheckGroup checkGroup);
    List<Integer> findCheckItemIdsByCheckGroupId(Integer id);
    void deleteAssociation(Integer id);
    long findSetmealCountByCheckGroupId(Integer id);
    public void deleteById(Integer id);
    List<CheckGroup> selectAll();
    List<CheckGroup> findCheckGroupById(Integer id);
}
