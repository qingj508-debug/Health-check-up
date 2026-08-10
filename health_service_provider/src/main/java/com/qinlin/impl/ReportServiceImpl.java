package com.qinlin.impl;

import com.qinlin.dao.MemberDao;
import com.qinlin.dao.OrderDao;
import com.qinlin.dao.SetmealDao;
import com.qinlin.service.ReportService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.*;

/**
 * 数据报表 Dubbo 服务实现
 */
@DubboService(interfaceClass = ReportService.class)
public class ReportServiceImpl implements ReportService {

    @Autowired
    private MemberDao memberDao;
    @Autowired
    private OrderDao orderDao;
    @Autowired
    private SetmealDao setmealDao;

    @Override
    public Map<String, Object> getDashboardData() {
        Map<String, Object> data = new LinkedHashMap<>();
        String today = LocalDate.now().toString();

        // ======== 概览卡片 ========
        data.put("totalMember", memberDao.findMemberTotalCount());
        data.put("totalOrder", orderDao.findOrderTotalCount());
        data.put("totalSetmeal", setmealDao.findSetmealTotalCount());
        data.put("todayNewMember", memberDao.findTodayNewMember(today));
        data.put("todayOrder", orderDao.findTodayOrderCount(today));
        data.put("todayVisits", orderDao.findTodayVisitsCount(today));

        // 本周数据
        LocalDate now = LocalDate.now();
        WeekFields wf = WeekFields.of(Locale.CHINA);
        LocalDate weekStart = now.with(wf.dayOfWeek(), 1);
        Map<String, Object> weekParams = new HashMap<>();
        weekParams.put("beginDate", weekStart.toString());
        weekParams.put("endDate", today);
        data.put("thisWeekOrder", orderDao.findOrderCountBetween(weekParams));

        // 本月数据
        LocalDate monthStart = now.withDayOfMonth(1);
        Map<String, Object> monthParams = new HashMap<>();
        monthParams.put("beginDate", monthStart.toString());
        monthParams.put("endDate", today);
        data.put("thisMonthOrder", orderDao.findOrderCountBetween(monthParams));

        // ======== 会员增长趋势 (近12月) ========
        data.put("memberMonths", memberDao.findMemberCountByMonth());

        // ======== 会员性别分布 ========
        data.put("memberSex", memberDao.findMemberSexDistribution());

        // ======== 近30天每日预约趋势 ========
        data.put("dailyOrders", orderDao.findDailyOrderCount());

        // ======== 预约状态分布 ========
        data.put("orderStatus", orderDao.findOrderStatusDistribution());

        // ======== 热门套餐 Top10 ========
        data.put("hotSetmeals", orderDao.findHotSetmeals());

        // ======== 月度营收 ========
        data.put("monthlyRevenue", orderDao.findMonthlyRevenue());

        return data;
    }
}
