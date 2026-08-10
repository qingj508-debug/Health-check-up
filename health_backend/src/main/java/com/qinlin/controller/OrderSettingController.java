package com.qinlin.controller;

import org.apache.dubbo.config.annotation.DubboReference;
import com.qinlin.constant.MessageConstant;
import com.qinlin.entity.Result;
import com.qinlin.pojo.OrderSetting;
import com.qinlin.service.OrderSettingService;
import com.qinlin.utils.DateUtils;
import com.qinlin.utils.POIUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ordersetting")
public class OrderSettingController {
    @DubboReference
    private OrderSettingService orderSettingService;
    /**
     * Excel文件上传，并解析文件内容保存到数据库
     * @param excelFile
     * @return
     */
    @PreAuthorize("hasAuthority('ORDERSETTING')")//权限校验
    @RequestMapping("/upload.do")
    public Result upload(@RequestParam("excelFile") MultipartFile excelFile){
        try {
//读取Excel文件数据
            List<String[]> list = POIUtils.readExcel(excelFile);
            if(list != null && list.size() > 0){
                List<OrderSetting> orderSettingList = new ArrayList<>();
                for (String[] strings : list) {
                    OrderSetting orderSetting =
                            new OrderSetting(DateUtils.parseString2Date(strings[0]),
                                    Integer.parseInt(strings[1]));
                    orderSettingList.add(orderSetting);
                }
                orderSettingService.add(orderSettingList);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(false, MessageConstant.IMPORT_ORDERSETTING_FAIL);
        }
        return new Result(true, MessageConstant.IMPORT_ORDERSETTING_SUCCESS);
    }
    /**
     * 根据日期查询预约设置数据
     * @param date
     * @return
     */
    @RequestMapping("/getOrderSettingByMonth.do")
    public Result getOrderSettingByMonth(String date){
        try {
            List<Map> list = orderSettingService.getOrderSettingByMonth(date);
            return new Result(true, MessageConstant.GET_ORDERSETTING_SUCCESS, list);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(false, MessageConstant.GET_ORDERSETTING_FAIL);
        }
    }
    /**
     * 根据指定日期修改可预约人数
     * @param map
     * @return
     */
    @PreAuthorize("hasAuthority('ORDERSETTING')")//权限校验
    @RequestMapping("/editNumberByDate.do")
    public Result editNumberByDate(@RequestBody Map map){
        try{
            orderSettingService.editNumberByDate(map);
//预约设置成功
            return new Result(true,MessageConstant.ORDERSETTING_SUCCESS);
        }catch (Exception e){
            e.printStackTrace();
//预约设置失败
            return new Result(false,MessageConstant.ORDERSETTING_FAIL);
        }
    }
}