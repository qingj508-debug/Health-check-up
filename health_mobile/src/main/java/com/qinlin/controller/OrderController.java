package com.qinlin.controller;

import org.apache.dubbo.config.annotation.DubboReference;
import com.aliyuncs.exceptions.ClientException;
import com.qinlin.constant.MessageConstant;
import com.qinlin.constant.RedisMessageConstant;
import com.qinlin.entity.Result;
import com.qinlin.pojo.Order;
import com.qinlin.service.OrderService;
import com.qinlin.utils.SMSUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {
    @DubboReference
    private OrderService orderService;
    @Autowired
    StringRedisTemplate redisTemplate; //操作k-v都是字符串的
    /**
     * 体检预约
     * @param map
     * @return
     */
    @RequestMapping("/submit.do")
    public Result submitOrder(@RequestBody Map map){
        String telephone = (String) map.get("telephone");
        String validateCode = (String) map.get("validateCode");
//从Redis中获取缓存的验证码，key为手机号+RedisConstant.SENDTYPE_ORDER
        String redisKey = telephone + RedisMessageConstant.SENDTYPE_ORDER;
        String codeInRedis = redisTemplate.opsForValue().get(redisKey);
        System.out.println("====================验证码校验====================");
        System.out.println("手机号: " + telephone);
        System.out.println("Redis Key: " + redisKey);
        System.out.println("Redis中的验证码: " + codeInRedis);
        System.out.println("用户输入的验证码: " + validateCode);
        System.out.println("==================================================");
//校验手机验证码
        if(codeInRedis == null || !codeInRedis.equals(validateCode)){
            return new Result(false, MessageConstant.VALIDATECODE_ERROR);
        }
        Result result = null;
//调用体检预约服务
        try{
            map.put("orderType", Order.ORDERTYPE_WEIXIN);
            result = orderService.order(map);
        }catch (Exception e){
            e.printStackTrace();
//预约失败
            return new Result(false, MessageConstant.ORDER_FULL);
        }
        if(result.isFlag()){
//预约成功，发送短信通知
            String orderDate = (String) map.get("orderDate");
            try {
                SMSUtils.sendShortMessage(SMSUtils.ORDER_NOTICE,telephone,orderDate);
            } catch (ClientException e) {
                e.printStackTrace();
            }
        }
        return result;
    }
    /**
     * 根据id查询预约信息，包括套餐信息和会员信息
     * @param id
     * @return
     */
    @RequestMapping("/findById.do")
    public Result findById(Integer id){
        try{
            Map map = orderService.findById(id);
//查询预约信息成功
            return new Result(true,MessageConstant.QUERY_ORDER_SUCCESS,map);
        }catch (Exception e){
            e.printStackTrace();
//查询预约信息失败
            return new Result(false,MessageConstant.QUERY_ORDER_FAIL);
        }
    }
}