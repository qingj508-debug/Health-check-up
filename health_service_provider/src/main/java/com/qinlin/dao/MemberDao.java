package com.qinlin.dao;

import com.github.pagehelper.Page;
import com.qinlin.pojo.Member;

import java.util.List;
import java.util.Map;

public interface MemberDao {
    public List<Member> findAll();
    public Page<Member> selectByCondition(String queryString);
    public void add(Member member);
    public void deleteById(Integer id);
    public Member findById(Integer id);
    public Member findByTelephone(String telephone);
    public void edit(Member member);
    public Integer findMemberCountBeforeDate(String date);
    public Integer findMemberCountByDate(String date);
    public Integer findMemberCountAfterDate(String date);
    public Integer findMemberTotalCount();
    /** 统计每月新增会员 (近12个月) */
    public List<Map<String,Object>> findMemberCountByMonth();
    /** 性别分布 */
    public List<Map<String,Object>> findMemberSexDistribution();
    /** 今日新增会员 */
    public Integer findTodayNewMember(String today);
}