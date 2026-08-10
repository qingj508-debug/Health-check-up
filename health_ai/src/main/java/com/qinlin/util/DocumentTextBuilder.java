package com.qinlin.util;

import com.qinlin.pojo.CheckGroup;
import com.qinlin.pojo.CheckItem;
import com.qinlin.pojo.Setmeal;

/**
 * 向量文档文本构建工具类。
 * <p>
 * 统一 VectorInitService 和 VectorSyncServiceImpl 的文本构建逻辑，消除重复代码。
 */
public final class DocumentTextBuilder {

    private DocumentTextBuilder() {}

    // ======================== 性别转换 ========================

    public static String sexToText(String sex) {
        if ("0".equals(sex)) return "不限";
        if ("1".equals(sex)) return "男";
        if ("2".equals(sex)) return "女";
        return sex != null ? sex : "不限";
    }

    // ======================== 套餐 ========================

    public static String buildSetmealText(Setmeal s) {
        String name = s.getName() != null ? s.getName() : "未知套餐";
        String sex = sexToText(s.getSex());
        String age = s.getAge() != null ? s.getAge() : "全年龄段";
        String price = s.getPrice() != null ? s.getPrice() + "元" : "价格待询";
        String remark = s.getRemark() != null ? s.getRemark() : "";
        String attention = s.getAttention() != null ? "注意事项：" + s.getAttention() : "";
        return String.format("体检套餐《%s》，价格为%s，适用性别%s，适用年龄%s。套餐介绍：%s。%s",
                name, price, sex, age, remark, attention);
    }

    // ======================== 检查组 ========================

    public static String buildCheckGroupText(CheckGroup g) {
        String name = g.getName() != null ? g.getName() : "未知检查组";
        String sex = sexToText(g.getSex());
        String remark = g.getRemark() != null ? "介绍：" + g.getRemark() : "";
        String attention = g.getAttention() != null ? "注意：" + g.getAttention() : "";
        return String.format("体检检查组《%s》，适用性别%s。%s。%s", name, sex, remark, attention);
    }

    // ======================== 检查项 ========================

    public static String buildCheckItemText(CheckItem item) {
        String name = item.getName() != null ? item.getName() : "未知检查项";
        String sex = sexToText(item.getSex());
        String age = item.getAge() != null ? "适用年龄" + item.getAge() : "";
        String price = item.getPrice() != null ? "价格" + item.getPrice() + "元" : "";
        String type = item.getType() != null ? ("1".equals(item.getType()) ? "检查类" : "检验类") : "";
        String remark = item.getRemark() != null ? "说明：" + item.getRemark() : "";
        String attention = item.getAttention() != null ? "注意：" + item.getAttention() : "";
        return String.format("体检检查项《%s》，类型%s，适用性别%s。%s。%s。%s。%s",
                name, type, sex, age, price, remark, attention);
    }

    // ======================== 文档 ID ========================

    public static String docId(String type, Integer id) {
        return type + "-" + id;
    }
}
