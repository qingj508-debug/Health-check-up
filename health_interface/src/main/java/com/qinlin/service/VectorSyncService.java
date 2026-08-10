package com.qinlin.service;

import com.qinlin.pojo.CheckGroup;
import com.qinlin.pojo.CheckItem;
import com.qinlin.pojo.Setmeal;

/**
 * 向量同步服务 — 在 MySQL 增删改时即时同步 Milvus 向量库。
 * <p>
 * health_service_provider 的 ServiceImpl 在 add/edit/delete 成功后调用本接口，
 * health_ai 负责实现并将数据写入 Milvus。
 */
public interface VectorSyncService {

    /** 新增或更新套餐向量文档 */
    void upsertSetmeal(Setmeal setmeal);

    /** 删除套餐向量文档 */
    void deleteSetmeal(Integer id);

    /** 新增或更新检查组向量文档 */
    void upsertCheckGroup(CheckGroup checkGroup);

    /** 删除检查组向量文档 */
    void deleteCheckGroup(Integer id);

    /** 新增或更新检查项向量文档 */
    void upsertCheckItem(CheckItem checkItem);

    /** 删除检查项向量文档 */
    void deleteCheckItem(Integer id);
}
