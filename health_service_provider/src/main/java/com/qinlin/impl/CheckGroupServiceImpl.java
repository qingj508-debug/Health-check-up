package com.qinlin.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.qinlin.dao.CheckGroupDao;
import com.qinlin.entity.PageResult;
import com.qinlin.pojo.CheckGroup;
import com.qinlin.service.CheckGroupService;
import com.qinlin.service.VectorSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@DubboService(interfaceClass = CheckGroupService.class)
@Transactional
public class CheckGroupServiceImpl implements CheckGroupService {
    @Autowired
    private CheckGroupDao checkGroupDao;
    @org.apache.dubbo.config.annotation.DubboReference(check = false)
    private VectorSyncService vectorSyncService;
    public void add(CheckGroup checkGroup, Integer[] checkitemIds) {
        //添加检查组基本信息
        checkGroupDao.add(checkGroup);
        //设置检查组和检查项的关联关系
        this.setCheckGroupAndCheckItem(checkGroup.getId(), checkitemIds);
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.upsertCheckGroup(checkGroup); } catch (Exception ignored) { }
        }).start();
    }
    public void setCheckGroupAndCheckItem(Integer checkGroupId, Integer[] checkitemIds) {
        if(checkitemIds != null && checkitemIds.length > 0){
            for (Integer checkitemId : checkitemIds) {
                //封装数据
                Map<String,Integer> map = new HashMap<>();
                map.put("checkgroupId",checkGroupId);
                map.put("checkitemId",checkitemId);
                //调用dao
                checkGroupDao.setCheckGroupAndCheckItem(map);
            }
        }
    }
    public PageResult pageQuery(Integer currentPage, Integer pageSize, String
            queryString) {
        PageHelper.startPage(currentPage,pageSize);
        Page<CheckGroup> page = checkGroupDao.selectByCondition(queryString);
        //Page继承自ArrayList但消费端没有pagehelper依赖，转成普通ArrayList避免反序列化问题
        return new PageResult(page.getTotal(),new ArrayList<>(page.getResult()));
    }
    public CheckGroup findById(Integer id) {
        return checkGroupDao.findById(id);
    }
    public List<Integer> findCheckItemIdsByCheckGroupId(Integer id) {
        return checkGroupDao.findCheckItemIdsByCheckGroupId(id);
    }
    //编辑检查组，同时需要更新和检查项的关联关系
    public void edit(CheckGroup checkGroup, Integer[] checkitemIds) {
//根据检查组id删除中间表数据（清理原有关联关系）
        checkGroupDao.deleteAssociation(checkGroup.getId());
//向中间表(t_checkgroup_checkitem)插入数据（建立检查组和检查项关联关系）
        setCheckGroupAndCheckItem(checkGroup.getId(),checkitemIds);
//更新检查组基本信息
        checkGroupDao.edit(checkGroup);
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.upsertCheckGroup(checkGroup); } catch (Exception ignored) { }
        }).start();
    }
    public void delete(Integer id) {
        //查询当前检查组是否被套餐引用
        long count = checkGroupDao.findSetmealCountByCheckGroupId(id);
        if(count > 0){
            //当前检查组被套餐引用，不能删除
            throw new RuntimeException("当前检查组被套餐引用，不能删除");
        }
        //删除检查组和检查项的关联关系
        checkGroupDao.deleteAssociation(id);
        //删除检查组
        checkGroupDao.deleteById(id);
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.deleteCheckGroup(id); } catch (Exception ignored) { }
        }).start();
    }
    //查询所有检查组
    public List<CheckGroup> findAll() {
        return checkGroupDao.selectAll();
    }
}
