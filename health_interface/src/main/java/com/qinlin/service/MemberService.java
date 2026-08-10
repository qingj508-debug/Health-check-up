package com.qinlin.service;

import com.qinlin.pojo.Member;

/*
会员接口
*/
public interface MemberService {
    public void add(Member member);
    public Member findByTelephone(String telephone);
}
