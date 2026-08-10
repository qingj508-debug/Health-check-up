package com.qinlin.impl;

import com.qinlin.pojo.CheckGroup;
import com.qinlin.pojo.CheckItem;
import com.qinlin.pojo.Setmeal;
import com.qinlin.service.VectorSyncService;
import com.qinlin.util.DocumentTextBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 向量同步服务实现 — 接收 health_service_provider 的调用，即时写入 Milvus。
 * <p>
 * 使用 {@link ReentrantLock} 保护向量库操作，防止并发 upsert/delete 导致数据不一致。
 */
@Slf4j
@DubboService(interfaceClass = VectorSyncService.class)
@RequiredArgsConstructor
public class VectorSyncServiceImpl implements VectorSyncService {

    private final VectorStore vectorStore;
    private final ReentrantLock lock = new ReentrantLock();

    // ======================== 套餐 ========================

    @Override
    public void upsertSetmeal(Setmeal s) {
        lock.lock();
        try {
            String docId = DocumentTextBuilder.docId("setmeal", s.getId());
            // Milvus add() 是 insert，不会覆盖旧数据，必须先删后插
            safeDelete(docId);
            Document doc = new Document(
                    docId,
                    DocumentTextBuilder.buildSetmealText(s),
                    Map.of("type", "setmeal",
                           "id", String.valueOf(s.getId()),
                           "name", s.getName() != null ? s.getName() : ""));
            vectorStore.add(List.of(doc));
            log.info("向量已同步: 套餐 id={} name={}", s.getId(), s.getName());
        } catch (Exception e) {
            log.error("向量同步失败 setmeal id={}: {}", s.getId(), e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteSetmeal(Integer id) {
        lock.lock();
        try {
            vectorStore.delete(List.of(DocumentTextBuilder.docId("setmeal", id)));
            log.info("向量已删除: 套餐 id={}", id);
        } catch (Exception e) {
            log.error("向量删除失败 setmeal id={}: {}", id, e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    // ======================== 检查组 ========================

    @Override
    public void upsertCheckGroup(CheckGroup g) {
        lock.lock();
        try {
            String docId = DocumentTextBuilder.docId("checkgroup", g.getId());
            safeDelete(docId);
            Document doc = new Document(
                    docId,
                    DocumentTextBuilder.buildCheckGroupText(g),
                    Map.of("type", "checkgroup",
                           "id", String.valueOf(g.getId()),
                           "name", g.getName() != null ? g.getName() : ""));
            vectorStore.add(List.of(doc));
            log.info("向量已同步: 检查组 id={} name={}", g.getId(), g.getName());
        } catch (Exception e) {
            log.error("向量同步失败 checkgroup id={}: {}", g.getId(), e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteCheckGroup(Integer id) {
        lock.lock();
        try {
            vectorStore.delete(List.of(DocumentTextBuilder.docId("checkgroup", id)));
            log.info("向量已删除: 检查组 id={}", id);
        } catch (Exception e) {
            log.error("向量删除失败 checkgroup id={}: {}", id, e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    // ======================== 检查项 ========================

    @Override
    public void upsertCheckItem(CheckItem item) {
        lock.lock();
        try {
            String docId = DocumentTextBuilder.docId("checkitem", item.getId());
            safeDelete(docId);
            Document doc = new Document(
                    docId,
                    DocumentTextBuilder.buildCheckItemText(item),
                    Map.of("type", "checkitem",
                           "id", String.valueOf(item.getId()),
                           "name", item.getName() != null ? item.getName() : ""));
            vectorStore.add(List.of(doc));
            log.info("向量已同步: 检查项 id={} name={}", item.getId(), item.getName());
        } catch (Exception e) {
            log.error("向量同步失败 checkitem id={}: {}", item.getId(), e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteCheckItem(Integer id) {
        lock.lock();
        try {
            vectorStore.delete(List.of(DocumentTextBuilder.docId("checkitem", id)));
            log.info("向量已删除: 检查项 id={}", id);
        } catch (Exception e) {
            log.error("向量删除失败 checkitem id={}: {}", id, e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    // ======================== 工具方法 ========================

    /**
     * 安全删除：忽略“文档不存在”的异常，确保 upsert 流程不因删除失败而中断。
     */
    private void safeDelete(String docId) {
        try {
            vectorStore.delete(List.of(docId));
        } catch (Exception ignored) {
            // 文档可能尚不存在（首次 upsert），忽略删除异常
        }
    }
}

