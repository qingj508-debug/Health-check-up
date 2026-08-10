package com.qinlin.dao;

import com.qinlin.pojo.Order;

import java.util.List;
import java.util.Map;

public interface OrderDao {
    public void add(Order order);
    public List<Order> findByCondition(Order order);
    public Map findById4Detail(Integer id);
    /** 预约总数 */
    public Integer findOrderTotalCount();
    /** 今日预约数 */
    public Integer findTodayOrderCount(String today);
    /** 今日到诊数 */
    public Integer findTodayVisitsCount(String today);
    /** 近30天每日预约趋势 */
    public List<Map<String,Object>> findDailyOrderCount();
    /** 预约状态分布 */
    public List<Map<String,Object>> findOrderStatusDistribution();
    /** 热门套餐 Top10 */
    public List<Map<String,Object>> findHotSetmeals();
    /** 月度营收 */
    public List<Map<String,Object>> findMonthlyRevenue();
    /** 本周/本月预约数 */
    public Integer findOrderCountBetween(Map<String,Object> params);
}
