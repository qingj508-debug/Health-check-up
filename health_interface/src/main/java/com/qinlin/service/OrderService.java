package com.qinlin.service;

import com.qinlin.entity.Result;

import java.util.Map;

public interface OrderService {
    //体检预约
    public Result order(Map map) throws Exception;
    //查询预约信息
    public Map findById(Integer id) throws Exception;
}