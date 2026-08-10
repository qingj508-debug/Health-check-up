package com.qinlin.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.qinlin.dao.CheckItemDao;
import com.qinlin.entity.PageResult;
import com.qinlin.pojo.CheckItem;
import com.qinlin.service.CheckItemService;
import com.qinlin.service.VectorSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DubboService(interfaceClass = CheckItemService.class)
@Transactional
public class CheckItemServiceImpl implements CheckItemService {
    @Autowired
    private CheckItemDao checkItemDao;
    @org.apache.dubbo.config.annotation.DubboReference(check = false)
    private VectorSyncService vectorSyncService;
    //新增
    public void add(CheckItem checkItem) {
        checkItemDao.add(checkItem);
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.upsertCheckItem(checkItem); } catch (Exception ignored) { }
        }).start();
    }
    public PageResult pageQuery(Integer currentPage, Integer pageSize, String
            queryString) {
//完成分页查询，基于myBatis框架提供的分页助手插件完成
        PageHelper.startPage(currentPage,pageSize);
        Page<CheckItem> page = checkItemDao.selectByCondition(queryString);
        return new PageResult(page.getTotal(),page.getResult());
    }
    //删除
    public void delete(Integer id) throws RuntimeException{
//查询当前检查项是否和检查组关联
        long count = checkItemDao.findCountByCheckItemId(id);
        if(count > 0){
//当前检查项被引用，不能删除
            throw new RuntimeException("当前检查项被引用，不能删除");
        }
        checkItemDao.deleteById(id);
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.deleteCheckItem(id); } catch (Exception ignored) { }
        }).start();
    }
    //编辑
    public void edit(CheckItem checkItem) {
        checkItemDao.edit(checkItem);
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.upsertCheckItem(checkItem); } catch (Exception ignored) { }
        }).start();
    }
    public CheckItem findById(Integer id) {
        return checkItemDao.findById(id);
    }
    public List<CheckItem> findAll() {
        return checkItemDao.selectAll();
    }
}
