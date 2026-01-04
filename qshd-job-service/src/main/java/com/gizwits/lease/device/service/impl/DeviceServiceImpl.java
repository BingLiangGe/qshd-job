package com.gizwits.lease.device.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.enums.DeleteStatus;
import com.gizwits.lease.boliwei.BoliweiCabinetProtocol;
import com.gizwits.lease.boliwei.BoliweiCtrlService;
import com.gizwits.lease.boliwei.BoliweiPasswordRParam;
import com.gizwits.lease.boliwei.BoliweiStateRParam;
import com.gizwits.lease.boliwei.BoliweiStateRParam.Door;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolFrom;
import com.gizwits.lease.cabinet.enums.CabinetAndrProtocolType;
import com.gizwits.lease.constant.DeviceOnlineStatus;
import com.gizwits.lease.device.cabinet2.CabinetInfoConfig;
import com.gizwits.lease.device.cabinet2.ota.dto.RemoteControllerAndrCabinetDto;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceExtBatteryDao;
import com.gizwits.lease.device.dao.DeviceExtCabinetPasswordDao;
import com.gizwits.lease.device.dto.DeviceBarcodeFeedbackDto;
import com.gizwits.lease.device.dto.DeviceCommandLogDto;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceExtBattery;
import com.gizwits.lease.device.entity.DeviceExtCabinetPassword;
import com.gizwits.lease.device.service.DeviceExtCabinetDoorService;
import com.gizwits.lease.device.service.DeviceService;
import com.gizwits.lease.device.service.IDeviceBarcodeFeedbackService;
import com.gizwits.lease.device.vo.CabinetBatteryInfoDto;
import com.gizwits.lease.device.vo.CabinetDoorVo;
import com.gizwits.lease.device.vo.DeviceBatteryReportVo;
import com.gizwits.lease.device.vo.DeviceExtBateryMapVo;
import com.gizwits.lease.enums.DeviceType;
import com.gizwits.lease.order.entity.OrderBatteryBase;
import com.gizwits.lease.order.service.OrderBaseService;
import com.gizwits.lease.util.CabinetControlLogUtil;
import com.gizwits.lease.util.DeviceControlAPI;
import com.gizwits.lease.util.SpecialProduct;
import com.gizwits.lease.utils.CabinetVersionUtils;
import com.gizwits.lease.utils.aes.AesCBCEncryptUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 设备表 服务实现类
 * </p>
 *
 * @author zhl
 * @since 2017-07-11
 */
@Service
public class DeviceServiceImpl implements DeviceService {
    protected static Logger logger = LoggerFactory.getLogger("DEVICE_LOGGER");

    @Autowired
    private OrderBaseService orderBaseService;

    @Autowired
    private DeviceExtBatteryDao deviceExtBatteryDao;

	@Autowired
	private DeviceExtCabinetDoorService deviceExtCabinetDoorService;
    @Autowired
    private DeviceExtCabinetPasswordDao deviceExtCabinetPasswordDao;

    @Autowired
    private CabinetControlLogUtil cabinetControlLogUtil;

    @Autowired
    private DeviceDao deviceDao;

    @Autowired
	private IDeviceBarcodeFeedbackService deviceBarcodeFeedbackService;

    @Autowired
    private BoliweiCtrlService boliweiCtrlService;

    @Override
    public Device getDeviceByMac(String mac) {
		QueryWrapper<Device> wrapper = new QueryWrapper<>();
        wrapper.eq("mac", mac).eq("is_deleted", DeleteStatus.NOT_DELETED.getCode());
        return deviceDao.selectOne(wrapper);
    }

	@Override
    public List<DeviceBatteryReportVo> getUncontrolledBatteryReport(int timeCacheMillis,Map<String, String> params){
        QueryWrapper<Device> where = new QueryWrapper<>();
        if(null != params){ //增加参数查询，-_-! 脏数据 6k+ 怎么玩？
        	Set<String> ks = params.keySet();
        	for(String k:ks){
        		String v = params.get(k);
        		where.eq(k, v);
        	}
        }
        //Calendar calendar = Calendar.getInstance();//此时打印它获取的是系统当前时间
        //calendar.add(Calendar.DATE, -1);    //得到前一天
        //String  yestedayDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(calendar.getTime());
        //where.eq("is_deleted", "0");//.lt("utime", yestedayDate);
        List<Device> devicesAll = deviceDao.selectList(where);
        List<Device> list  = new ArrayList<Device>();
        List<String> cabinetIds = new ArrayList<String>();
        for (Device device : devicesAll) {
        	if(2 == device.getType().intValue()){ //电池
            	if(0 != device.getIsDeleted().intValue()){
            		continue;//过滤删除掉的数据，但下面的脏数据用到
            	}
        		list.add(device);
        	}else if(1 == device.getType().intValue()){ //柜子
        		cabinetIds.add(device.getSno());
        	}
		}
        //不在订单, 获取在使用中的 Mac 地址
        List<String> orderIds = getInUseOrderSnos();
        StringBuffer debug = new StringBuffer();
        debug.append("在用户订单中 " + orderIds.size() + "\n");

		Set<String> feedbackSets = getFactoryFeedback();
        debug.append("在工厂反馈中 " + feedbackSets.size() + "\n");

        CabinetBatteryInfoDto cabinetBatteryMap = getCabinetBatteryInfo(timeCacheMillis);
        debug.append("在柜子中 " + cabinetBatteryMap.getCabinetSnos().size() + "\n");

        Set<String> orderCabinetIds = new HashSet<String>(orderIds);
        debug.append("去掉订单重复电池SNO（脏数据）后，订单数量 " + orderCabinetIds.size() + "\n");
        //debug.append("user order " + snosNotIn +"\n");
        //debug.append("cabinet2 " + cabinetBatteryMap.getCabinetSnos() +"\n");
        orderCabinetIds.addAll(cabinetBatteryMap.getCabinetSnos());
        orderCabinetIds.addAll(feedbackSets);
        debug.append("合计在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");


        debug.append("过滤柜子的脏数据: ");
        for (Iterator<String> iterator = orderCabinetIds.iterator(); iterator.hasNext();) {
			String sno = iterator.next();
			if(cabinetIds.contains(sno)){
				iterator.remove();//过滤掉可能包含的柜子，脏数据
				debug.append(sno+",");
			}
		}
        debug.append("\n过滤脏数据后，在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");

        if(CollectionUtils.isNotEmpty(orderCabinetIds)){
        	//where.notIn("sno", snosNotIn); //用 where的 SQL太长
        }
        List<DeviceBatteryReportVo> result = new ArrayList<DeviceBatteryReportVo>();

        debug.append("所有的电池数量 " + list.size() + ", sql = "+where.toString()+"\n");
		Map<String, DeviceExtBattery> barCodeMapAll = cabinetBatteryMap.getBarCodeMapAll();
		int filterSize = 0;
        //debug.append("snosNotIn " + snosNotIn +"\n");
        //debug.append("Filter ");
        Map<String, Integer> notFilters = new HashMap<String, Integer>();
        for(String no:orderCabinetIds){
        	notFilters.put(no, 0);
        }
        for(Device device : list){
        	if(orderCabinetIds.contains(device.getSno())){
        		filterSize++;
                //debug.append(device.getSno() + ",");
        		notFilters.put(device.getSno(), 1);
        		continue;
        	}
        	DeviceBatteryReportVo vo = toDeviceBatteryReportVo(device);
        	String barCode = null;
        	try {
				barCode = barCodeMapAll.get(device.getSno()).getBarCode();
			} catch (Exception e) {
			}
        	vo.setBarCode(barCode);
        	result.add(vo);
        }

        debug.append("没有过滤到的电池（订单或柜子中存在，但在设备表中不存在） : ");
        Set<String> keys = notFilters.keySet();
        int notFilter = 0;
        for(String key:keys){
        	Integer value = notFilters.get(key);
        	if(1 ==value.intValue()){
        		continue;
        	}
        	notFilter++;
        	debug.append("'"+key + "',");
        }
        debug.append("\n过滤到的电池数量： " + filterSize + "\n");
        debug.append("\n没过滤的电池数量： " + notFilter + "\n");
        debug.append("不受控制的电池数量: " + result.size() + "\n");
        logger.warn("UncontrolledBatteryReport info \n{}", debug.toString());
        return result;
    }

	@Override
    public List<DeviceBatteryReportVo> getControlledBatteryReport(int timeCacheMillis,Map<String, String> params){
        QueryWrapper<Device> where = new QueryWrapper<>();
        if(null != params){ //增加参数查询，-_-! 脏数据 6k+ 怎么玩？
        	Set<String> ks = params.keySet();
        	for(String k:ks){
        		String v = params.get(k);
        		where.eq(k, v);
        	}
        }
        //Calendar calendar = Calendar.getInstance();//此时打印它获取的是系统当前时间
        //calendar.add(Calendar.DATE, -1);    //得到前一天
        //String  yestedayDate = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss").format(calendar.getTime());
        //where.eq("is_deleted", "0");//.lt("utime", yestedayDate);
        List<Device> devicesAll = deviceDao.selectList(where);
        List<Device> list  = new ArrayList<Device>();
        List<String> cabinetIds = new ArrayList<String>(); 
        for (Device device : devicesAll) {
        	if(2 == device.getType().intValue()){ //电池
            	if(0 != device.getIsDeleted().intValue()){
            		continue;//过滤删除掉的数据，但下面的脏数据用到
            	}
        		list.add(device);
        	}else if(1 == device.getType().intValue()){ //柜子
        		cabinetIds.add(device.getSno());
        	}
		}
        //不在订单, 获取在使用中的 Mac 地址
        List<String> orderIds = getInUseOrderSnos();
        StringBuffer debug = new StringBuffer();
        debug.append("在用户订单中 " + orderIds.size() + "\n");
                
		Set<String> feedbackSets = getFactoryFeedback();
        debug.append("在工厂反馈中 " + feedbackSets.size() + "\n");
        
        CabinetBatteryInfoDto cabinetBatteryMap = getCabinetBatteryInfo(timeCacheMillis);
        debug.append("在柜子中 " + cabinetBatteryMap.getCabinetSnos().size() + "\n");
		
        Set<String> orderCabinetIds = new HashSet<String>(orderIds);
        debug.append("去掉订单重复电池SNO（脏数据）后，订单数量 " + orderCabinetIds.size() + "\n");
        //debug.append("user order " + snosNotIn +"\n");
        //debug.append("cabinet2 " + cabinetBatteryMap.getCabinetSnos() +"\n");
        orderCabinetIds.addAll(cabinetBatteryMap.getCabinetSnos());
        orderCabinetIds.addAll(feedbackSets);
        debug.append("合计在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");
               
        
        debug.append("过滤柜子的脏数据: ");
        for (Iterator<String> iterator = orderCabinetIds.iterator(); iterator.hasNext();) {
			String sno = iterator.next();
			if(cabinetIds.contains(sno)){
				iterator.remove();//过滤掉可能包含的柜子，脏数据
				debug.append(sno+",");
			}			
		}
        debug.append("\n过滤脏数据后，在(订单 + 工厂反馈 + 柜子)中 " + orderCabinetIds.size() + "\n");
        
        if(CollectionUtils.isNotEmpty(orderCabinetIds)){
        	//where.notIn("sno", snosNotIn); //用 where的 SQL太长
        }
        List<DeviceBatteryReportVo> result = new ArrayList<DeviceBatteryReportVo>(); 
        
        debug.append("所有的电池数量 " + list.size() + ", sql = "+where.toString()+"\n");
		Map<String, DeviceExtBattery> barCodeMapAll = cabinetBatteryMap.getBarCodeMapAll();
		int filterSize = 0;
        //debug.append("snosNotIn " + snosNotIn +"\n");
        //debug.append("Filter ");
        Map<String, Integer> notFilters = new HashMap<String, Integer>();
        for(String no:orderCabinetIds){
        	notFilters.put(no, 0);
        }
        for(Device device : list){
        	if(!orderCabinetIds.contains(device.getSno())){ //这里过滤非
        		continue;
        	}
    		filterSize++;
    		notFilters.put(device.getSno(), 1);
        	DeviceBatteryReportVo vo = toDeviceBatteryReportVo(device);
        	String barCode = null;
        	try {
				barCode = barCodeMapAll.get(device.getSno()).getBarCode();
			} catch (Exception e) {
			}
        	vo.setBarCode(barCode);
        	result.add(vo);
        }
        
        debug.append("在订单、柜子、工厂反馈中存在，但在设备表中不存在 : ");
        Set<String> keys = notFilters.keySet();
        int notFilter = 0;
        for(String key:keys){
        	Integer value = notFilters.get(key);
        	if(1 ==value.intValue()){
        		continue;
        	}
        	notFilter++;
        	debug.append("'"+key + "',");
        }
        debug.append("\n过滤到的电池数量： " + filterSize + "\n");
        debug.append("\n没过滤的电池数量： " + notFilter + "\n");
        debug.append("受控制的电池数量: " + result.size() + "\n");
        logger.warn("ControlledBatteryReport info \n{}", debug.toString());
        return result;
    }

    @Override
    public List<Device> getAllOnLineCabinetDevice() {
        QueryWrapper<Device> wrapper = new QueryWrapper<>();
        wrapper.eq("type", DeviceType.CABINET.getType())
                .eq("is_deleted", DeleteStatus.NOT_DELETED.getCode())
                .eq("online_status", DeviceOnlineStatus.ONLINE.getCode());
        List<Device> mlists = deviceDao.selectList(wrapper);
        return mlists;
    }


    private Set<String> getFactoryFeedback() {
		List<DeviceBarcodeFeedbackDto> feedbacks = deviceBarcodeFeedbackService.readDeviceBarcodeFeedbackDtoListByParams(new HashMap<String, Object>());
		Set<String> feedbackSets = new HashSet<String>();
		for(DeviceBarcodeFeedbackDto f:feedbacks){
			feedbackSets.add(f.getSnos());
		}
		return feedbackSets;
	}


	private DeviceBatteryReportVo toDeviceBatteryReportVo(Device d) {
		DeviceBatteryReportVo vo = new DeviceBatteryReportVo();
		vo.setActivatedTime(d.getActivatedTime());
    	String activateStatus = "未知";
    	try {
			if(1 == d.getActivateStatus().intValue()){
				activateStatus = "未激活";
			}
			if(2 == d.getActivateStatus().intValue()){
				activateStatus = "激活";
			}
		} catch (Exception e) {
		}
		vo.setActivateStatus(activateStatus ); // 激活状态：1未激活 2激活
    	vo.setCity(d.getCity());
    	vo.setCountry(d.getCountry());
    	vo.setCtime(d.getCtime());
    	vo.setEntryTime(d.getEntryTime());
    	String faultStatus = "未知";
    	try {
			if(6 == d.getFaultStatus().intValue()){
				faultStatus = "故障";
			}
			if(8 == d.getFaultStatus().intValue()){
				faultStatus = "正常";
			}
		} catch (Exception e) {
		}
		vo.setFaultStatus(faultStatus );
    	vo.setLastOnlineTime(d.getLastOnlineTime());
    	vo.setLatitude(d.getLatitude());
    	vo.setLocationUtime(d.getLocationUtime());
    	vo.setLongitude(d.getLongitude());
    	vo.setMac(d.getMac());
    	vo.setName(d.getName());
    	String onlineStatus = "未知";
    	try {
			if(1 == d.getOnlineStatus().intValue()){
				onlineStatus = "在线";
			}
			if(2 == d.getOnlineStatus().intValue()){
				onlineStatus = "离线";
			}
		} catch (Exception e2) {
		}
		vo.setOnlineStatus(onlineStatus );
    	vo.setProvince(d.getProvince());
    	vo.setShiftOutTime(d.getShiftOutTime());
    	vo.setSno(d.getSno());
    	String status = "未知"; //0:入库 1:出库 2:服务中 3:暂停服务 4:已返厂 5:已报废
    	try {
			if(0 == d.getStatus().intValue()){
				status = "入库";
			}
			if(1 == d.getStatus().intValue()){
				status = "出库";
			}
			if(2 == d.getStatus().intValue()){
				status = "服务中";
			}
			if(3 == d.getStatus().intValue()){
				status = "暂停服务";
			}
			if(4 == d.getStatus().intValue()){
				status = "已返厂";
			}
			if(5 == d.getStatus().intValue()){
				status = "已报废";
			}
		} catch (Exception e1) {
		}
		vo.setStatus(status );
    	vo.setUtime(d.getUtime());
    	String workStatus ="未知";//0:离线,1:空闲 2:使用中 3:故障中 4:禁用
    	try {
			if(0 == d.getWorkStatus().intValue()){
				workStatus ="离线";
			}
			if(1 == d.getWorkStatus().intValue()){
				workStatus ="空闲 ";
			}
			if(2 == d.getWorkStatus().intValue()){
				workStatus ="使用中";
			}
			if(3 == d.getWorkStatus().intValue()){
				workStatus ="故障中";
			}
			if(4 == d.getWorkStatus().intValue()){
				workStatus ="禁用";
			}
		} catch (Exception e) {
		}
		vo.setWorkStatus(workStatus );
		return vo;
	}
	
	private List<CabinetDoorVo> getRedisCabinetBoors(int timeCacheMillis){
        QueryWrapper<Device> wrapperLaunch = new QueryWrapper<>();
        wrapperLaunch.eq("type",1).eq("is_deleted", 0).eq("online_status",1);
        List<Device> cabinets = deviceDao.selectList(wrapperLaunch);
        List<CabinetDoorVo> result = new ArrayList<CabinetDoorVo>();
        for(Device cabinet : cabinets){
        	BoliweiStateRParam boliweiStateRParam = null;
			try {
				boliweiStateRParam = deviceExtCabinetDoorService.getBoliweiStateRParam(cabinet, timeCacheMillis);
			} catch (Exception e) {
				logger.warn("Boliwei get Cabinet Door error : cabinet2={}, timeCacheMillies={}, error={}", cabinet, timeCacheMillis, e);
				e.printStackTrace();
			}
			if(null == boliweiStateRParam){
				continue;
			}
        	List<Door> doors = boliweiStateRParam.getDoors();
        	for(Door door:doors){// null
        		if(StringUtils.isEmpty(door.getSn()) || StringUtils.equals("null", door.getSn())){
        			door.setSn(null);
        		}
        		result.add(new CabinetDoorVo(door, boliweiStateRParam));
        		//barCodes.add(door.getSn()); //柜门内电池的sn, 电池条码, DeviceExtCabinetDoorDto.barCode
        	}
        }	
        return result;
	}

	public List<CabinetDoorVo> getRedisCabinetBoorsAndSno(int timeCacheMillis){
		List<CabinetDoorVo> doors = getRedisCabinetBoors(timeCacheMillis);
		Map<String, DeviceExtBattery> mapBarCodeToSno = getMapSnoToBarCodeFromDb().getMapBarCode();       
		for(CabinetDoorVo vo :doors){
			DeviceExtBattery deb = mapBarCodeToSno.get(vo.getSn());
			if(null != deb){
				vo.setSno(deb.getSno());
				vo.setCabinetSno(deb.getCabinetSno());
			}    
		}
	     return doors;
	}

	private CabinetBatteryInfoDto getCabinetBatteryInfo(int timeCacheMillis) {
		List<CabinetDoorVo> doors = getRedisCabinetBoors(timeCacheMillis);
        Set<String> barCodes = new HashSet<String>();
    	for(CabinetDoorVo door:doors){// null
    		if(StringUtils.isEmpty(door.getSn()) || StringUtils.equals("null", door.getSn().toLowerCase())){
    			continue;
    		}
    		barCodes.add(door.getSn()); //柜门内电池的sn, 电池条码, DeviceExtCabinetDoorDto.barCode
    	}
		Set<String> inCabinetSnos = new HashSet<String>(); //在柜中的电池
		Map<String, DeviceExtBattery> mapSnoToBarCodeAll = getMapSnoToBarCodeFromDb().getMapSno();
        Set<String> snos = mapSnoToBarCodeAll.keySet();
        for(String sno : snos){
        	String barCode = mapSnoToBarCodeAll.get(sno).getBarCode();
        	if(!barCodes.contains(barCode)){ //过滤不必要的。
        		continue;
        	}
        	inCabinetSnos.add(sno);
        }
        return new CabinetBatteryInfoDto(inCabinetSnos, mapSnoToBarCodeAll);
	}

	private DeviceExtBateryMapVo getMapSnoToBarCodeFromDb(){
        QueryWrapper<DeviceExtBattery> wrapperBarCode = new QueryWrapper<DeviceExtBattery>();
        wrapperBarCode.eq("is_deleted", "0");
        //wrapperBarCode.in("bar_code", barCodes);
        //wrapperBarCode.setSqlSelect("sno,bar_code");
        List<DeviceExtBattery> list = deviceExtBatteryDao.selectList(wrapperBarCode);
		Map<String, DeviceExtBattery> mapBarCode = new HashMap<String, DeviceExtBattery>();
		Map<String, DeviceExtBattery> mapSno = new HashMap<String, DeviceExtBattery>();
        for(DeviceExtBattery deviceExtBattery:list){
        	mapBarCode.put(deviceExtBattery.getBarCode(), deviceExtBattery);
        	mapSno.put(deviceExtBattery.getSno(), deviceExtBattery);
        }
        return new DeviceExtBateryMapVo(mapBarCode, mapSno);
	}

	private List<String> getInUseOrderSnos() {
        List<OrderBatteryBase> list = getBatteryInUserOrder();
        List<String> snos = new ArrayList<String>();
        for(OrderBatteryBase ob : list){
        	snos.add(ob.getBatterySno());
        }
		return snos;
	}


	@Override
	public List<OrderBatteryBase> getBatteryInUserOrder() {
//		QueryWrapper<OrderBase> wrapper = new QueryWrapper<>();
//		wrapper.eq("order_status", "4").eq("is_deleted", "0");
//		return orderBaseService.selectList(wrapper);
		return orderBaseService.getDeviceBatteryList(4);
	}

    @Override
    public boolean sendPassword(Device device, String password) {
	    boolean result= false;
        BoliweiPasswordRParam rParam = new BoliweiPasswordRParam();
        rParam.setPasswd(password);
        rParam.setTs(Long.toString(System.currentTimeMillis()));

        BoliweiCabinetProtocol protocol = new BoliweiCabinetProtocol(BoliweiCabinetProtocol.OP_SET_PASSWD_A);

        String datarParam = aesToPassword( JSONObject.toJSONString( rParam));
        protocol.setCrypt_conent(datarParam);

        String data = JSONObject.toJSONString(protocol);
        logger.info("===>  {}发送密码{}", device.getSno(), data);
        //下发记录，存入数据
        DeviceExtCabinetPassword cabinetPassword = new DeviceExtCabinetPassword();
        cabinetPassword.setCabinetMac(device.getMac());
        cabinetPassword.setCabinetSno(device.getSno());
        cabinetPassword.setCtime(new Date());
        cabinetPassword.setType(1);
        cabinetPassword.setReturnCabinetPassword(rParam.getPasswd());
        deviceExtCabinetPasswordDao.insert(cabinetPassword);
        boolean isNewCabinet = CabinetVersionUtils.isAndroidCabinet (device);
        if (isNewCabinet){
            RemoteControllerAndrCabinetDto remoteControllerAndrCabinetDto = new RemoteControllerAndrCabinetDto ();
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolType (CabinetAndrProtocolType.OUT_BATTERY_THRESHOLD.getType ());
            remoteControllerAndrCabinetDto.setCabinetAndrProtocolFrom (CabinetAndrProtocolFrom.BACKEND_JS.getType ());
            CabinetInfoConfig cabinetInfoConfig = new CabinetInfoConfig ();
            cabinetInfoConfig.setCabinet_login_password (password);
            cabinetInfoConfig.setIs_config_out_bar_value (false);
            remoteControllerAndrCabinetDto.setCabinetInfoConfig (cabinetInfoConfig);
            result = boliweiCtrlService.remoteControllerAndrCabinet (device,remoteControllerAndrCabinetDto);
        }else{
            result = DeviceControlAPI.remoteControlRaw(SpecialProduct.BOLIWEI_CABINET_PK, device.getGizDid(), data,null);

            //写入kafka,推送指令
            DeviceCommandLogDto log = new DeviceCommandLogDto();
            Date nowDate = new Date();
            log.setCabinetMac(device.getMac());
            log.setCtime(nowDate);
            log.setCabinetType(1);
            log.setFrom(CabinetAndrProtocolFrom.BACKEND_JS.getType());
            log.setOrderType("下发柜子密码");
            log.setDataInfo(data);
            cabinetControlLogUtil.cabinetControlLog(log);

        }


        return result;
    }
    private String aesToPassword(String password) {
        String encryptStr = AesCBCEncryptUtils.encrypt(AesCBCEncryptUtils.KEY, AesCBCEncryptUtils.INITVECTOR, password);
        logger.info("===> 加密后16进制的密文:{} ", encryptStr);
        return encryptStr;
    }
}
