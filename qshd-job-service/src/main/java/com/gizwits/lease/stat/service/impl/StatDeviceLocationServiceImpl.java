package com.gizwits.lease.stat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.boot.utils.ParamUtil;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceLaunchAreaDao;
import com.gizwits.lease.stat.dao.StatDeviceLocationDao;
import com.gizwits.lease.stat.entity.StatDeviceLocation;
import com.gizwits.lease.stat.service.StatDeviceLocationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 设备地图分布统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-14
 */
@Service
public class StatDeviceLocationServiceImpl implements StatDeviceLocationService {
    @Autowired
    private StatDeviceLocationDao statDeviceLocationDao;
    @Autowired
    private DeviceDao deviceDao;
    @Autowired
    private DeviceLaunchAreaDao deviceLaunchAreaDao;

    protected static Logger logger = LoggerFactory.getLogger(StatDeviceLocation.class);

    @Override
    public void setDataForLocation() {
        logger.info("=====================开始导入设备分布:" + DateKit.getTimestampString(new Date()));
        Date yesterday = DateKit.addDate(new Date(), -1);
        // List<StatDeviceLocation> statDeviceLocationList = new ArrayList<>();
        //查询所有存在于设备表中的ownerId
        List<Integer> idList = deviceDao.getDiffOwnerId();
//        ExecutorService executorService = Executors.newFixedThreadPool(10);
        //根据sysUserId获取产品id对应的List<省名,设备数>
        for (int i = 0; i < idList.size(); ++i) {
            final int index = i;
            // executorService.execute(() -> {
            try {
                Integer ownerId = idList.get(index);
                //根据ownerId获取对应的productIdList
                this.setDataForLocationByOwnerId(yesterday, ownerId);
                logger.info("=======================sysUserId:" + ownerId + "导入设备分布成功");
            } catch (Exception e) {
                logger.warn("=======================sysUserId:" + idList.get(index) + "导入设备分布失败,原因如下：" + e);
                e.printStackTrace();
            }
            // });
        }
    }

    private void setDataForLocationByOwnerId(Date yesterday, Integer ownerId) {
        List<Integer> productIdList = deviceDao.getProductId(ownerId);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String time = sdf.format(yesterday);
        for (int k = 0; k < productIdList.size(); ++k) {
            Integer productId = productIdList.get(k);
            //根据sysUserId和productId获取List<省，设备数>
            List<Map<String, Number>> mapDeviceList = deviceLaunchAreaDao.findProvinceAndCount(ownerId, productId);
            // Integer total = deviceDao.getTotalBySysUserIdAndIsNotDeleted(ownerId, productId, yesterday);
            if (ownerId == 57) {
                int a = 0;
            }
            for (int j = 0; j < mapDeviceList.size(); ++j) {
                Map<String, Number> mapDevice = mapDeviceList.get(j);
                //如果省名存在
                if (mapDevice.get("province") != null) {
                    StatDeviceLocation statDeviceLocation = statDeviceLocationDao.selectOne(
                            new QueryWrapper<StatDeviceLocation>().eq("sys_user_id", ownerId).eq("province", mapDevice.get("province"))
                            .like("ctime", time));
                    boolean isAdd = Boolean.FALSE;
                    if (ParamUtil.isNullOrEmptyOrZero(statDeviceLocation)) {
                        statDeviceLocation = new StatDeviceLocation();
                        isAdd = Boolean.TRUE;
                    }
                    statDeviceLocation.setSysUserId(ownerId);
                    statDeviceLocation.setProvince(String.valueOf(mapDevice.get("province")));
                    int deviceCount = mapDevice.get("count").intValue();
                    // Double propotion = total != 0 ? (double) deviceCount / total : 0.0;//如果total为0会怎样???
                    statDeviceLocation.setDeviceCount(deviceCount);
                    statDeviceLocation.setCtime(yesterday);
                    // statDeviceLocation.setProportion(propotion);
                    statDeviceLocation.setProductId(productId);
                    if(isAdd){
                        statDeviceLocationDao.insert(statDeviceLocation);
                    }else{
                        statDeviceLocationDao.updateById(statDeviceLocation);
                    }
                }
            }
            //未分配投放点的设备
            Integer deviceWithoutArea = deviceDao.getDeviceWithoutArea(ownerId, productId);
            if (!ParamUtil.isNullOrEmptyOrZero(deviceWithoutArea)) {
                StatDeviceLocation statDeviceLocation = statDeviceLocationDao.selectOne(new QueryWrapper<StatDeviceLocation>().eq("sys_user_id", ownerId).eq("province", "其他")
                        .like("ctime", time));
                boolean isAdd = Boolean.FALSE;
                if (ParamUtil.isNullOrEmptyOrZero(statDeviceLocation)) {
                    statDeviceLocation = new StatDeviceLocation();
                    isAdd = Boolean.TRUE;
                }
                statDeviceLocation.setSysUserId(ownerId);
                statDeviceLocation.setProvince("其他");
                // Double propotion = (total != 0 ? (double) deviceWithoutArea / total : 0.0);//如果total为0会怎样???
                statDeviceLocation.setDeviceCount(deviceWithoutArea);
                statDeviceLocation.setCtime(yesterday);
                // statDeviceLocation.setProportion(propotion);
                if(isAdd){
                    statDeviceLocationDao.insert(statDeviceLocation);
                }else{
                    statDeviceLocationDao.updateById(statDeviceLocation);
                }
            }
        }

    }
}
