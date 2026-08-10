package com.qinlin.controller;

import com.qinlin.entity.Result;
import com.qinlin.service.ReportService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/report")
public class ReportController {

    @DubboReference
    private ReportService reportService;

    /** 获取会员数据 */
    @GetMapping("/getMemberReport.do")
    public Result getMemberReport() {
        Map<String, Object> d = reportService.getDashboardData();
        Map<String, Object> result = new LinkedHashMap<>();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> mm = (List<Map<String, Object>>) d.get("memberMonths");
        if (mm != null) {
            result.put("months", mm.stream().map(m -> m.get("months")).collect(Collectors.toList()));
            result.put("memberCount", mm.stream().map(m -> m.get("count")).collect(Collectors.toList()));
        } else {
            result.put("months", Collections.emptyList());
            result.put("memberCount", Collections.emptyList());
        }
        result.put("totalMember", d.get("totalMember"));
        result.put("todayNewMember", d.get("todayNewMember"));
        result.put("memberSex", d.get("memberSex"));
        return new Result(true, "成功", result);
    }

    /** 获取套餐数据 */
    @GetMapping("/getSetmealReport.do")
    public Result getSetmealReport() {
        Map<String, Object> d = reportService.getDashboardData();
        Map<String, Object> result = new LinkedHashMap<>();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> hot = (List<Map<String, Object>>) d.get("hotSetmeals");
        if (hot != null && !hot.isEmpty()) {
            result.put("setmealNames", hot.stream().map(h -> h.get("name")).collect(Collectors.toList()));
            List<Map<String, Object>> counts = new ArrayList<>();
            for (Map<String, Object> h : hot) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", h.get("name"));
                item.put("value", h.get("count"));
                counts.add(item);
            }
            result.put("setmealCount", counts);
        } else {
            result.put("setmealNames", Collections.emptyList());
            result.put("setmealCount", Collections.emptyList());
        }
        return new Result(true, "成功", result);
    }

    /** 获取运营数据 */
    @GetMapping("/getBusinessReportData.do")
    public Result getBusinessReportData() {
        Map<String, Object> d = reportService.getDashboardData();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("reportDate", java.time.LocalDate.now().toString());
        result.put("todayNewMember", d.get("todayNewMember"));
        result.put("totalMember", d.get("totalMember"));
        result.put("thisWeekNewMember", 0);
        result.put("thisMonthNewMember", 0);
        result.put("todayOrderNumber", d.get("todayOrder"));
        result.put("todayVisitsNumber", d.get("todayVisits"));
        result.put("thisWeekOrderNumber", d.get("thisWeekOrder"));
        result.put("thisWeekVisitsNumber", 0);
        result.put("thisMonthOrderNumber", d.get("thisMonthOrder"));
        result.put("thisMonthVisitsNumber", 0);
        // 热门套餐
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> hot = (List<Map<String, Object>>) d.get("hotSetmeals");
        List<Map<String, Object>> hotSetmeal = new ArrayList<>();
        int total = 0;
        if (hot != null) {
            for (Map<String, Object> h : hot) {
                total += ((Number) h.getOrDefault("count", 0)).intValue();
            }
            for (Map<String, Object> h : hot) {
                int c = ((Number) h.getOrDefault("count", 0)).intValue();
                Map<String, Object> item = new HashMap<>();
                item.put("name", h.get("name"));
                item.put("setmeal_count", c);
                item.put("proportion", total > 0 ? String.format("%.1f%%", c * 100.0 / total) : "0%");
                hotSetmeal.add(item);
            }
        }
        result.put("hotSetmeal", hotSetmeal);
        result.put("dailyOrders", d.get("dailyOrders"));
        result.put("monthlyRevenue", d.get("monthlyRevenue"));
        result.put("orderStatus", d.get("orderStatus"));
        return new Result(true, "成功", result);
    }

    /** 导出运营数据Excel(CSV) */
    @GetMapping("/exportBusinessReport.do")
    public void exportBusinessReport(HttpServletResponse response) {
        @SuppressWarnings("unchecked")
        Map<String, Object> d = (Map<String, Object>) getBusinessReportData().getData();
        try {
            response.setContentType("application/vnd.ms-excel");
            response.setCharacterEncoding("UTF-8");
            String fileName = URLEncoder.encode("运营数据报表_" + LocalDate.now() + ".csv", "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);
            // BOM for Excel to recognize UTF-8
            OutputStream os = response.getOutputStream();
            os.write(new byte[]{(byte)0xEF, (byte)0xBB, (byte)0xBF});
            StringBuilder sb = new StringBuilder();
            sb.append("运营数据统计\n");
            sb.append("日期,").append(d.get("reportDate")).append("\n\n");
            sb.append("会员数据统计\n");
            sb.append("新增会员数,").append(d.get("todayNewMember")).append("\n");
            sb.append("总会员数,").append(d.get("totalMember")).append("\n");
            sb.append("本周新增会员数,").append(d.get("thisWeekNewMember")).append("\n");
            sb.append("本月新增会员数,").append(d.get("thisMonthNewMember")).append("\n\n");
            sb.append("预约到诊数据统计\n");
            sb.append("今日预约数,").append(d.get("todayOrderNumber")).append("\n");
            sb.append("今日到诊数,").append(d.get("todayVisitsNumber")).append("\n");
            sb.append("本周预约数,").append(d.get("thisWeekOrderNumber")).append("\n");
            sb.append("本周到诊数,").append(d.get("thisWeekVisitsNumber")).append("\n");
            sb.append("本月预约数,").append(d.get("thisMonthOrderNumber")).append("\n");
            sb.append("本月到诊数,").append(d.get("thisMonthVisitsNumber")).append("\n\n");
            sb.append("热门套餐\n");
            sb.append("套餐名称,预约数量,占比\n");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> hot = (List<Map<String, Object>>) d.get("hotSetmeal");
            if (hot != null) {
                for (Map<String, Object> h : hot) {
                    sb.append(h.get("name")).append(",");
                    sb.append(h.get("setmeal_count")).append(",");
                    sb.append(h.get("proportion")).append("\n");
                }
            }
            os.write(sb.toString().getBytes(StandardCharsets.UTF_8));
            os.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** 导出运营数据PDF */
    @GetMapping("/exportBusinessReport4PDF.do")
    public void exportBusinessReport4PDF(HttpServletResponse response) {
        // PDF导出：与Excel使用相同CSV格式（可后续替换为真实PDF生成）
        exportBusinessReport(response);
    }
}
