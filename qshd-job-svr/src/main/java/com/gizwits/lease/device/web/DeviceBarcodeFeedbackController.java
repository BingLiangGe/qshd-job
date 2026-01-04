package com.gizwits.lease.device.web;


import com.alibaba.fastjson.JSON;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.IDeviceBarcodeFeedbackService;
import com.gizwits.lease.device.vo.CabinetDoorVo;
import com.gizwits.lease.device.vo.DeviceBarcodeFeedbackReportVo;
import com.gizwits.lease.device.vo.DeviceBatteryReportVo;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.util.PoiExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * 这里处理导入的条形码数据信息
 * 
 * @author chendegui
 *
 */
@Api(value = "/device/report", description = "条形码反馈管理")
@RestController
public class DeviceBarcodeFeedbackController extends BaseController {

    Logger log = LoggerFactory.getLogger(DeviceBarcodeFeedbackController.class);

	@Autowired
	private IDeviceBarcodeFeedbackService deviceBarcodeFeedbackService;

    @Autowired
    private DeviceService deviceService;

	@RequestMapping(value = "/device/report/barcode/feedback/list", method = { RequestMethod.GET })
	@ApiOperation(value = "反馈的电池列表", httpMethod = "GET", notes = "反馈的电池列表") //, response = DataVo.class
	public ResponseObject<List<DeviceBarcodeFeedbackReportVo>> getFeedbackBatteryList(HttpServletResponse response) {
        String logPrefix = "###getFeedbackBatteryList 反馈的电池列表";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

		List<DeviceBarcodeFeedbackReportVo> list = deviceBarcodeFeedbackService.getFeedbackBatteryList(null);
        String filename = "反馈的电池列表";
        String sheetName = "反馈的电池列表";
        String[] titles = {"产品ID","反馈角色","提供条码","搜索","系统条码","反馈时间","备注","设备序列号","设备添加时间","设备更新时间","设备名称","MAC地址","设备工作状态","在线状态","设备状态","经度","维度","最后上线时间"};
        String[] properties = {"productId","feedbackMan","fbBarCode","searchKey","sysBarCode","feedbackTime","remark","sno","ctime","utime","name","mac","workStatus","onlineStatus","status","longitude","latitude","lastOnlineTime"};
        try {
            filename = new String(URLEncoder.encode(filename, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }
        PoiExcelUtils.exportExcel(filename, sheetName, titles, properties, list, response);

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
		return success(list);
	}


    //用户订单中的电池
    @RequestMapping("/device/report/getBatteryInUserOrder")
	@ApiOperation(value = "用户订单中的电池", httpMethod = "GET", notes = "用户订单中的电池") //, response = DataVo.class
    public void getBatteryInUserOrder(HttpServletResponse response) {
        String logPrefix = "###getBatteryInUserOrder 用户订单中的电池";
        log.info("{}  开始", logPrefix);
        long time  = System.currentTimeMillis();

        List<OrderBatteryBase> list = deviceService.getBatteryInUserOrder();
        String filename = "在用户订单中的电池";
        String sheetName = "在用户订单中的电池";
        String[] titles = {"订单号", "设备号", "条形号"};
        String[] properties = {"orderNo", "batterySno", "batteryBarCode"};
        try {
            filename = new String(URLEncoder.encode(filename, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }
        PoiExcelUtils.exportExcel(filename, sheetName, titles, properties, list, response);

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
        //return JSON.toJSONString(list);
    }


    //在柜子中的电池  
    @RequestMapping("/device/report/getBatteriesInCabinets")
	@ApiOperation(value = "在柜子中的电池", httpMethod = "GET", notes = "在柜子中的电池") //, response = DataVo.class
    public void getBatteriesInCabinets(HttpServletResponse response,
                                       @ApiParam(required = true, name = "timeCacheMillis", value = "缓存的微秒") @RequestParam(value = "timeCacheMillis", required = true)
                                               Integer timeCacheMillis) {
        String logPrefix = "###getBatteriesInCabinets 在柜子中的电池";
        log.info("{}  开始  timeCacheMillis = {}", logPrefix, timeCacheMillis);
        long time  = System.currentTimeMillis();

        if (null == timeCacheMillis) {
            timeCacheMillis = 10000;
        }
        List<CabinetDoorVo> list = deviceService.getRedisCabinetBoorsAndSno(timeCacheMillis);
        //再排除在订单中的
        List<OrderBatteryBase> orders = deviceService.getBatteryInUserOrder();
        List<String> snos = new ArrayList<String>();
        for (OrderBatteryBase ob : orders) {
            snos.add(ob.getBatterySno());
        }
        for (Iterator<OrderBatteryBase> iterator = orders.iterator(); iterator.hasNext(); ) {
            OrderBatteryBase orderBase = iterator.next();
            if (StringUtils.isEmpty(orderBase.getBatterySno())) {
                continue;
            }
            if (snos.contains(orderBase.getBatterySno())) {
                iterator.remove();
            }
        }
        String filename = "在柜子中的电池";
        String sheetName = "在柜子中的电池";
        String[] titles = {"货柜号", "柜子-可借用数量", "柜子-可还数量", "柜子-状态", "电池-设备序列号", "电池-条码", "电池-序号", "电池-状态", "电池-门锁状态", "电池-电池锁状态", "电池-电压", "电池-容量", "电池-剩余电量"};
        String[] properties = {"cabinetSno", "borrow_avail", "repay_avail", "statusCabinet", "sno", "sn", "index", "status", "d_locker", "b_locker", "vol", "cap", "energy_left"};
        try {
            filename = new String(URLEncoder.encode(filename, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }
        PoiExcelUtils.exportExcel(filename, sheetName, titles, properties, list, response);

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
        //return JSON.toJSONString(list);
    }

    //不受控的电池报表
    @RequestMapping("/device/report/getUncontrolledBatteryReport")
	@ApiOperation(value = "不受控的电池报表", httpMethod = "GET", notes = "不受控的电池报表") //, response = DataVo.class
    public void getUncontrolledBatteryReport(HttpServletResponse response,
                                             @ApiParam(required = true, name = "timeCacheMillis", value = "缓存的微秒") @RequestParam(value = "timeCacheMillis", required = true) Integer timeCacheMillis,
                                             @ApiParam(required = false, name = "wheres", value = "查询Device的JSON") @RequestParam(value = "wheres", required = false) String jsonWhere) {
        String logPrefix = "###getUncontrolledBatteryReport 不受控的电池报表";
        log.info("{}  开始  timeCacheMillis = {}, jsonWhere = {}", logPrefix, timeCacheMillis, jsonWhere);
        long time  = System.currentTimeMillis();

	    if (null == timeCacheMillis) {
            timeCacheMillis = 10000;
        }
        Map<String, String> params = null;
        try {
            params = JSON.parseObject(jsonWhere, Map.class);
        } catch (Exception e1) {
        }

        List<DeviceBatteryReportVo> list = deviceService.getUncontrolledBatteryReport(timeCacheMillis, params);
        String filename = "不受控的电池报表";
        String sheetName = "收到消息的电池";
        String[] titles = {"设备序列号", "电池条码", "设备名称", "MAC地址", "设备工作状态", "设备在线状态", "设备故障状态", "设备状态", "激活状态", "添加时间", "更新时间", "位置更新时间", "最后上线时间", "激活时间", "入库时间", "出库时间", "经度", "维度", "国家", "省", "市"};
        String[] properties = {"sno", "barCode", "name", "mac", "workStatus", "onlineStatus", "faultStatus", "status", "activateStatus", "ctime", "utime", "locationUtime", "lastOnlineTime", "activatedTime", "entryTime", "shiftOutTime", "longitude", "latitude", "country", "province", "city"};
        try {
            filename = new String(URLEncoder.encode(filename, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }
        PoiExcelUtils.exportExcel(filename, sheetName, titles, properties, list, response);

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
        //return JSON.toJSONString(list);
    }


    //受控的电池报表
    @RequestMapping("/device/report/getControlledBatteryReport")
	@ApiOperation(value = "受控的电池报表", httpMethod = "GET", notes = "受控的电池报表") //, response = DataVo.class
    public void getControlledBatteryReport(HttpServletResponse response,
                                             @ApiParam(required = true, name = "timeCacheMillis", value = "缓存的微秒") @RequestParam(value = "timeCacheMillis", required = true) Integer timeCacheMillis,
                                             @ApiParam(required = false, name = "wheres", value = "查询Device的JSON") @RequestParam(value = "wheres", required = false) String jsonWhere) {
        String logPrefix = "###getControlledBatteryReport 受控的电池报表";
        log.info("{}  开始  timeCacheMillis = {}, jsonWhere = {}", logPrefix, timeCacheMillis, jsonWhere);
        long time  = System.currentTimeMillis();

	    if (null == timeCacheMillis) {
            timeCacheMillis = 10000;
        }
        Map<String, String> params = null;
        try {
            params = JSON.parseObject(jsonWhere, Map.class);
        } catch (Exception e1) {
        }

        List<DeviceBatteryReportVo> list = deviceService.getControlledBatteryReport(timeCacheMillis, params);
        String filename = "受控的电池报表";
        String sheetName = "收到消息的电池";
        String[] titles = {"设备序列号", "电池条码", "设备名称", "MAC地址", "设备工作状态", "设备在线状态", "设备故障状态", "设备状态", "激活状态", "添加时间", "更新时间", "位置更新时间", "最后上线时间", "激活时间", "入库时间", "出库时间", "经度", "维度", "国家", "省", "市"};
        String[] properties = {"sno", "barCode", "name", "mac", "workStatus", "onlineStatus", "faultStatus", "status", "activateStatus", "ctime", "utime", "locationUtime", "lastOnlineTime", "activatedTime", "entryTime", "shiftOutTime", "longitude", "latitude", "country", "province", "city"};
        try {
            filename = new String(URLEncoder.encode(filename, "UTF-8"));
        } catch (UnsupportedEncodingException e) {
        }
        PoiExcelUtils.exportExcel(filename, sheetName, titles, properties, list, response);

        log.info("{}  结束  耗时{}/毫秒", logPrefix, (System.currentTimeMillis() - time) );
        //return JSON.toJSONString(list);
    }

    
}