package com.gizwits.lease.device.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gizwits.lease.device.dao.BatteryDoubtLossDao;
import com.gizwits.lease.device.entity.BatteryDoubtLoss;
import com.gizwits.lease.device.service.BatteryDoubtLossService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 电池疑似丢失记录列表 服务实现类
 * </p>
 *
 * @author fuzball
 * @since 2019-01-22
 */
@Service
public class BatteryDoubtLossServiceImpl extends ServiceImpl<BatteryDoubtLossDao, BatteryDoubtLoss> implements BatteryDoubtLossService {

}
