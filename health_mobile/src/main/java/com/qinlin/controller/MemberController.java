package com.qinlin.controller;

import org.apache.dubbo.config.annotation.DubboReference;
import com.alibaba.fastjson2.JSON;
import com.qinlin.constant.MessageConstant;
import com.qinlin.constant.RedisMessageConstant;
import com.qinlin.entity.Result;
import com.qinlin.pojo.Member;
import com.qinlin.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 会员登录
 */
@RestController
@RequestMapping("/member")
public class MemberController {
    @DubboReference
    private MemberService memberService;
    @Autowired
    StringRedisTemplate redisTemplate; //操作k-v都是字符串的
    //使用手机号和验证码登录
    @RequestMapping("/login.do")
    public Result login(HttpServletResponse response, @RequestBody Map map){
        String telephone = (String) map.get("telephone");
        String validateCode = (String) map.get("validateCode");
//从Redis中获取缓存的验证码
        String codeInRedis =redisTemplate.opsForValue().get(telephone+
                RedisMessageConstant.SENDTYPE_LOGIN);
        if(codeInRedis == null || !codeInRedis.equals(validateCode)){
//验证码输入错误
            return new Result(false, MessageConstant.VALIDATECODE_ERROR);
        }else{
//验证码输入正确
//判断当前用户是否为会员
            Member member = memberService.findByTelephone(telephone);
            if(member == null){
//当前用户不是会员，自动完成注册
                member = new Member();
                member.setPhoneNumber(telephone);
                member.setRegTime(new Date());
                memberService.add(member);
            }
//登录成功
//写入Cookie，跟踪用户
            Cookie cookie = new Cookie("login_member_telephone",telephone);
            cookie.setPath("/");//路径
            cookie.setMaxAge(60*60*24*30);//有效期30天
            response.addCookie(cookie);
//保存会员信息到Redis中
            String json = JSON.toJSON(member).toString();
            redisTemplate.opsForValue().set(telephone,json,60*30,
                    TimeUnit.SECONDS);
            return new Result(true, MessageConstant.LOGIN_SUCCESS);
        }
    }
}