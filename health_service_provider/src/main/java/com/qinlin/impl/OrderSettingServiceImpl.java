package com.qinlin.impl;

import org.apache.dubbo.config.annotation.DubboService;
import com.qinlin.dao.OrderSettingDao;
import com.qinlin.pojo.OrderSetting;
import com.qinlin.service.OrderSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Calendar;

@DubboService(interfaceClass = OrderSettingService.class)
@Transactional
public class OrderSettingServiceImpl implements OrderSettingService {
    @Autowired
    private OrderSettingDao orderSettingDao;
    //批量添加
    public void add(List<OrderSetting> list) {
        if(list != null && list.size() > 0){
            for (OrderSetting orderSetting : list) {
//检查此数据（日期）是否存在
                long count =
                        orderSettingDao.findCountByOrderDate(orderSetting.getOrderDate());
                if(count > 0){
//已经存在，执行更新操作
                    orderSettingDao.editNumberByOrderDate(orderSetting);
                }else{
//不存在，执行添加操作
                    orderSettingDao.add(orderSetting);
                }
            }
        }
    }
    //根据月份查询预约设置数据
    public List<Map> getOrderSettingByMonth(String date) {
        //date格式：yyyy-MM，计算当月实际天数
        try {
            String[] arr = date.split("-");
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(arr[0]), Integer.parseInt(arr[1]) - 1, 1);
            int lastDay = cal.getActualMaximum(Calendar.DATE);
            String beginDate = date + "-1";
            String endDate = date + "-" + lastDay;
            Map<String,String> map = new HashMap<>();
            map.put("beginDate",beginDate);
            map.put("endDate",endDate);
            return orderSettingDao.getOrderSettingByMonth(map);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    //根据日期编辑可预约人数
    public void editNumberByDate(Map map) {
        //先查询当前日期是否已有记录
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date orderDate = sdf.parse((String) map.get("orderDate"));
            long count = orderSettingDao.findCountByOrderDate(orderDate);
            if(count > 0){
                //已有记录，执行更新
                orderSettingDao.editNumberByDate(map);
            }else{
                //没有记录，新增一条
                OrderSetting orderSetting = new OrderSetting();
                orderSetting.setOrderDate(orderDate);
                orderSetting.setNumber(Integer.parseInt(map.get("number").toString()));
                orderSetting.setReservations(0);//新增记录，已预约人数初始为0
                orderSettingDao.add(orderSetting);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
