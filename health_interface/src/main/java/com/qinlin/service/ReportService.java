package com.qinlin.service;

import java.util.Map;

/**
 * 数据报表 Dubbo 接口
 */
public interface ReportService {
    /** 获取仪表盘全部数据 */
    Map<String, Object> getDashboardData();
}
