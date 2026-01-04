package com.gizwits.lease.station.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.lease.enums.StationActivateStatus;
import com.gizwits.lease.station.dao.StationmasterActivityDao;
import com.gizwits.lease.station.entity.StationmasterActivity;
import com.gizwits.lease.station.service.StationmasterActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zsy
 * @since 2019-05-27
 */
@Service
public class StationmasterActivityServiceImpl implements StationmasterActivityService {


    @Autowired
    private StationmasterActivityDao stationmasterActivityDao;
    @Override
    public void updatActivtyStatus(StationmasterActivity activity){
        Date nowDate = new Date();
        Integer status = activity.getStatus();
        Date startTime = activity.getStartTime();
        Date endTime = activity.getEndTime();
        //更新活动状态
//          2 待上线  ---> 3 已上线 / 4 已结束
        if(StationActivateStatus.WAIT_ONLINE.getCode().equals(status)){
            if (startTime.before(nowDate) && endTime.after(nowDate)){ //2 待上线  ---> 3 已上线
                activity.setStatus(StationActivateStatus.ONLINEiNG.getCode());
                activity.setUtime(nowDate);
                activity.updateById();
            }
            if(endTime.before(nowDate)){ // 2 待上线  --->  4 已结束
                updateStatusEnd(activity);
            }
        }
//          3 已上线 --> 4 已结束
        if(StationActivateStatus.ONLINEiNG.getCode().equals(activity.getStatus())){
            if(endTime.before(nowDate)){
                updateStatusEnd(activity);
            }
        }

    }


    private void updateStatusEnd(StationmasterActivity sa){
        sa.setStatus(StationActivateStatus.END.getCode());
        sa.setUtime(new Date());
        sa.updateById();
    }

    @Override
    public List<StationmasterActivity> getCanRebateActivity(String city) {
        QueryWrapper<StationmasterActivity> wrapper = new QueryWrapper<>();
        wrapper.eq("city", city);
        ArrayList<Integer> list = new ArrayList<>();
        list.add(StationActivateStatus.WAIT_ONLINE.getCode());
        list.add(StationActivateStatus.ONLINEiNG.getCode());
        wrapper.in("rebate_status",list);
        return stationmasterActivityDao.selectList(wrapper);
    }

}
