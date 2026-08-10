package com.qinlin.impl;

import org.apache.dubbo.config.annotation.DubboService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.qinlin.constant.RedisConstant;
import com.qinlin.dao.SetmealDao;
import com.qinlin.entity.PageResult;
import com.qinlin.pojo.Setmeal;
import com.qinlin.service.SetmealService;
import com.qinlin.service.VectorSyncService;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.view.freemarker.FreeMarkerConfigurer;

import java.io.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * 体检套餐服务实现类
 */
@DubboService(interfaceClass = SetmealService.class)
@Transactional
public class SetmealServiceImpl implements SetmealService {
    @Autowired
    private SetmealDao setmealDao;
    @Autowired
    StringRedisTemplate redisTemplate;
    @Autowired
    private FreeMarkerConfigurer freeMarkerConfigurer;
    @Value("${out_put_path}")
    private String outputpath;
    @org.apache.dubbo.config.annotation.DubboReference(check = false)
    private VectorSyncService vectorSyncService;
    //新增套餐
    public void add(Setmeal setmeal, Integer[] checkgroupIds) {
        setmealDao.add(setmeal);
        if(checkgroupIds != null && checkgroupIds.length > 0){
//绑定套餐和检查组的多对多关系
            setSetmealAndCheckGroup(setmeal.getId(),checkgroupIds);
        }
//将图片名称保存到Redis
        savePic2Redis(setmeal.getImg());
        //新增套餐后需要重新生成静态页面
        generateMobileStaticHtml();
        // 同步向量库（异步，失败不影响主流程）
        new Thread(() -> {
            try { vectorSyncService.upsertSetmeal(setmeal); } catch (Exception ignored) { }
        }).start();
    }
    //将图片名称保存到Redis
    private void savePic2Redis(String pic){
        redisTemplate.opsForSet().add(RedisConstant.SETMEAL_PIC_DB_RESOURCES,pic);
    }
    //绑定套餐和检查组的多对多关系
    private void setSetmealAndCheckGroup(Integer id, Integer[]
            checkgroupIds) {
        for (Integer checkgroupId : checkgroupIds) {
            Map<String,Integer> map = new HashMap<>();
            map.put("setmeal_id",id);
            map.put("checkgroup_id",checkgroupId);
            setmealDao.setSetmealAndCheckGroup(map);
        }
    }
    public PageResult pageQuery(Integer currentPage, Integer pageSize, String
            queryString) {
        PageHelper.startPage(currentPage,pageSize);
        Page<Setmeal> page = setmealDao.selectByCondition(queryString);
        return new PageResult(page.getTotal(),page.getResult());
    }
    //编辑套餐，同时需要更新和检查组的关联关系
    public void edit(Setmeal setmeal, Integer[] checkgroupIds){
        //根据套餐id删除中间表数据（清理原有关联关系）
        setmealDao.deleteAssociation(setmeal.getId());
        //向中间表(t_setmeal_checkgroup)插入数据（建立套餐和检查组关联关系）
        setSetmealAndCheckGroup(setmeal.getId(),checkgroupIds);
        //更新套餐基本信息
        setmealDao.edit(setmeal);
        //将图片名称保存到Redis
        savePic2Redis(setmeal.getImg());
        //重新生成静态页面
        generateMobileStaticHtml();
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.upsertSetmeal(setmeal); } catch (Exception ignored) { }
        }).start();
    }
    //根据套餐id查询关联的检查组id
    public List<Integer> findCheckGroupIdsBySetmealId(Integer id) {
        return setmealDao.findCheckGroupIdsBySetmealId(id);
    }
    //删除套餐
    public void delete(Integer id) {
        //查询当前套餐是否被订单引用
        long count = setmealDao.findOrderCountBySetmealId(id);
        if(count > 0){
            throw new RuntimeException("当前套餐被订单引用，不能删除");
        }
        //删除套餐和检查组的关联关系
        setmealDao.deleteAssociation(id);
        //删除套餐
        setmealDao.deleteById(id);
        //删除该套餐对应的静态详情页文件
        deleteStaticDetailHtml(id);
        //重新生成静态页面
        generateMobileStaticHtml();
        // 同步向量库
        new Thread(() -> {
            try { vectorSyncService.deleteSetmeal(id); } catch (Exception ignored) { }
        }).start();
    }
    public List<Setmeal> findAll() {
        return setmealDao.findAll();
    }
    public Setmeal findById(int id) {
        return setmealDao.findById(id);
    }
    //生成静态页面
    public void generateMobileStaticHtml() {
//准备模板文件中所需的数据
        List<Setmeal> setmealList = this.findAll();
//生成套餐列表静态页面
        generateMobileSetmealListHtml(setmealList);
//生成套餐详情静态页面（多个）
        generateMobileSetmealDetailHtml(setmealList);
    }
    //生成套餐列表静态页面
    public void generateMobileSetmealListHtml(List<Setmeal> setmealList) {
        Map<String, Object> dataMap = new HashMap<String, Object>();
        dataMap.put("setmealList", setmealList);
        this.generateHtml("mobile_setmeal.ftl","m_setmeal.html",dataMap);
    }
    //生成套餐详情静态页面（多个）
    public void generateMobileSetmealDetailHtml(List<Setmeal> setmealList)
    {
        for (Setmeal setmeal : setmealList) {
            Map<String, Object> dataMap = new HashMap<String, Object>();
            dataMap.put("setmeal", this.findById(setmeal.getId()));
            this.generateHtml("mobile_setmeal_detail.ftl",
                    "setmeal_detail_"+setmeal.getId()+".html",
                    dataMap);
        }
    }
    public void generateHtml(String templateName, String htmlPageName, Map<String, Object> dataMap) {
        Configuration configuration = freeMarkerConfigurer.getConfiguration();
        Writer out = null;
        try {
            // 加载模版文件
            Template template = configuration.getTemplate(templateName);
            // 生成数据
            File docFile = new File(outputpath + File.separator + htmlPageName);
            out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(docFile)));
            // 输出文件
            template.process(dataMap, out);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("生成静态页面失败: " + templateName, e);
        } finally {
            try {
                if (null != out) {
                    out.flush();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    //删除指定套餐的静态详情页文件
    private void deleteStaticDetailHtml(Integer setmealId) {
        File detailFile = new File(outputpath + File.separator + "setmeal_detail_" + setmealId + ".html");
        if (detailFile.exists()) {
            boolean deleted = detailFile.delete();
            if (!deleted) {
                System.err.println("警告: 删除静态详情页文件失败: " + detailFile.getAbsolutePath());
            }
        }
    }
}