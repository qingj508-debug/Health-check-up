package com.qinlin.service;

import com.qinlin.dao.CheckGroupDao;
import com.qinlin.dao.CheckItemDao;
import com.qinlin.dao.SetmealDao;
import com.qinlin.pojo.CheckGroup;
import com.qinlin.pojo.CheckItem;
import com.qinlin.pojo.Setmeal;
import com.qinlin.util.DocumentTextBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 向量初始化服务 — 应用启动时将 MySQL 中全量数据写入 Milvus。
 * <p>
 * 启动时采用比对策略：通过 Redis 记录已同步的文档 ID，
 * 仅将新增的文档写入 Milvus、删除已移除的文档，避免重复。
 * <p>
 * 后续增删改由 health_service_provider 调用
 * {@link VectorSyncService} 即时同步。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VectorInitService implements CommandLineRunner {

    private static final String SYNCED_IDS_KEY = "vector:synced:ids";

    private final SetmealDao setmealDao;
    private final CheckGroupDao checkGroupDao;
    private final CheckItemDao checkItemDao;
    private final VectorStore vectorStore;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public void run(String... args) {
        try {
            rebuildAll();
            log.info("向量初始化完成");
        } catch (Exception e) {
            log.error("向量初始化失败，请稍后调用 POST /api/ai/reindex 手动重试", e);
        }
    }

    /**
     * 全量比对重建：与 Redis 记录的已同步 ID 比对，仅写入新增/变更文档，删除已移除文档。
     * <p>
     * 不会无脑全量覆盖，避免每次重启都产生重复数据。
     */
    public String rebuildAll() {
        try {
            // 1. 构建当前 MySQL 全量文档
            List<Document> allDocs = new ArrayList<>();
            allDocs.addAll(buildSetmealDocs());
            allDocs.addAll(buildCheckGroupDocs());
            allDocs.addAll(buildCheckItemDocs());

            Set<String> currentIds = allDocs.stream()
                    .map(Document::getId)
                    .collect(Collectors.toSet());

            // 2. 获取 Redis 中已同步的文档 ID
            Set<Object> rawSyncedIds = redisTemplate.opsForSet().members(SYNCED_IDS_KEY);
            Set<String> syncedIds = rawSyncedIds != null
                    ? rawSyncedIds.stream().map(Object::toString).collect(Collectors.toSet())
                    : Collections.emptySet();

            // 3. 比对：找出需要新增的文档（当前有、之前没同步过）
            List<Document> toAdd = allDocs.stream()
                    .filter(doc -> !syncedIds.contains(doc.getId()))
                    .collect(Collectors.toList());

            // 4. 找出需要从 Milvus 删除的文档（之前同步过、现在已经不存在了）
            List<String> toDelete = syncedIds.stream()
                    .filter(id -> !currentIds.contains(id))
                    .collect(Collectors.toList());

            int addedCount = 0;
            int deletedCount = 0;

            // 5. 执行增量写入
            if (!toAdd.isEmpty()) {
                vectorStore.add(toAdd);
                addedCount = toAdd.size();
                log.info("向量增量写入 {} 条", addedCount);
            }

            // 6. 执行过期删除
            if (!toDelete.isEmpty()) {
                vectorStore.delete(toDelete);
                deletedCount = toDelete.size();
                log.info("向量删除过期 {} 条", deletedCount);
            }

            // 7. 更新 Redis 已同步 ID 集合
            redisTemplate.delete(SYNCED_IDS_KEY);
            if (!currentIds.isEmpty()) {
                redisTemplate.opsForSet().add(SYNCED_IDS_KEY, currentIds.toArray());
            }

            String result = String.format("向量同步完成 — 总量:%d 新增:%d 删除:%d 跳过:%d",
                    allDocs.size(), addedCount, deletedCount, allDocs.size() - addedCount);
            log.info(result);
            return result;
        } catch (Exception e) {
            log.error("向量全量同步失败", e);
            return "向量全量同步失败: " + e.getMessage();
        }
    }

    // ======================== 构建文档（委托 DocumentTextBuilder） ========================

    private List<Document> buildSetmealDocs() {
        List<Setmeal> list = setmealDao.findAll();
        List<Document> docs = new ArrayList<>();
        for (Setmeal s : list) {
            docs.add(new Document(
                    DocumentTextBuilder.docId("setmeal", s.getId()),
                    DocumentTextBuilder.buildSetmealText(s),
                    Map.of("type", "setmeal",
                           "id", String.valueOf(s.getId()),
                           "name", s.getName() != null ? s.getName() : "")));
        }
        log.info("构建套餐文档 {} 条", docs.size());
        return docs;
    }

    private List<Document> buildCheckGroupDocs() {
        List<CheckGroup> list = checkGroupDao.findAll();
        List<Document> docs = new ArrayList<>();
        for (CheckGroup g : list) {
            docs.add(new Document(
                    DocumentTextBuilder.docId("checkgroup", g.getId()),
                    DocumentTextBuilder.buildCheckGroupText(g),
                    Map.of("type", "checkgroup",
                           "id", String.valueOf(g.getId()),
                           "name", g.getName() != null ? g.getName() : "")));
        }
        log.info("构建检查组文档 {} 条", docs.size());
        return docs;
    }

    private List<Document> buildCheckItemDocs() {
        List<CheckItem> list = checkItemDao.findAll();
        List<Document> docs = new ArrayList<>();
        for (CheckItem item : list) {
            docs.add(new Document(
                    DocumentTextBuilder.docId("checkitem", item.getId()),
                    DocumentTextBuilder.buildCheckItemText(item),
                    Map.of("type", "checkitem",
                           "id", String.valueOf(item.getId()),
                           "name", item.getName() != null ? item.getName() : "")));
        }
        log.info("构建检查项文档 {} 条", docs.size());
        return docs;
    }
}

