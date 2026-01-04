package com.gizwits.lease.stat.service.impl;

import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.stat.dao.StatUserLocationDao;
import com.gizwits.lease.stat.entity.StatUserLocation;
import com.gizwits.lease.stat.service.StatUserLocationService;
import com.gizwits.lease.user.dao.UserDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户地图分布统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-14
 */
@Service
public class StatUserLocationServiceImpl implements StatUserLocationService {

    @Autowired
    private StatUserLocationDao statUserLocationDao;

    @Autowired
    private UserDao userDao;

    protected static Logger logger = LoggerFactory.getLogger("USER_LOGGER");


    @Override
    public void setDataForLocation(Date today) {
        logger.info("=====================用户分布统计开始" + DateKit.getTimestampString(today));
        Date yesterday = DateKit.addDate(today, -1);
        //找出用户存在的sysUserId
        List<Integer> idList = userDao.getDiffSysUserId();
        //根据sysUserId获取List<省名，用户数>
//        ExecutorService executorService = Executors.newFixedThreadPool(10);
        for (int i = 0; i < idList.size(); ++i) {
            final int index = i;
            // executorService.execute(new Runnable() {
            //     @Override
            //     public void run() {
            Integer sysUserId = idList.get(index);
            try {
                List<Map<String, Object>> mapAreaList = userDao.findProvinceAndCount(sysUserId);
                Integer total = userDao.getTotal(sysUserId);
                for (int j = 0; j < mapAreaList.size(); ++j) {
                    Map<String, Object> mapArea = mapAreaList.get(j);
                    Object province = mapArea.get("province");
                    if (province == null) {
                        province = "其他";
                    }
                    StatUserLocation statUserLocation = new StatUserLocation();
                    statUserLocation.setSysUserId(sysUserId);
                    statUserLocation.setCtime(yesterday);
                    statUserLocation.setProvince(province.toString());
                    Object count = mapArea.get("count");
                    statUserLocation.setUserCount(Integer.valueOf(count.toString()));
                    statUserLocationDao.insert(statUserLocation);
                }
            } catch (Exception e) {
                logger.warn("=======================用户：" + sysUserId + "导入用户分布失败，原因如下：" + e.getMessage());
                e.printStackTrace();
            }
            //     }
            // });
        }
    }
}
