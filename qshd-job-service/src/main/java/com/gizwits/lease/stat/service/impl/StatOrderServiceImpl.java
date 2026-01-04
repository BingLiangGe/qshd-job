package com.gizwits.lease.stat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.sys.dao.SysUserDao;
import com.gizwits.boot.sys.entity.SysUser;
import com.gizwits.boot.utils.DateKit;
import com.gizwits.lease.constant.OrderStatus;
import com.gizwits.lease.device.dao.DeviceDao;
import com.gizwits.lease.device.dao.DeviceLaunchAreaDao;
import com.gizwits.lease.device.entity.Device;
import com.gizwits.lease.device.entity.DeviceLaunchArea;
import com.gizwits.lease.manager.dao.AgentDao;
import com.gizwits.lease.manager.dao.OperatorDao;
import com.gizwits.lease.manager.entity.Agent;
import com.gizwits.lease.manager.entity.Operator;
import com.gizwits.lease.order.dao.OrderBaseDao;
import com.gizwits.lease.order.entity.OrderBase;
import com.gizwits.lease.stat.dao.StatOrderDao;
import com.gizwits.lease.stat.entity.StatOrder;
import com.gizwits.lease.stat.service.StatOrderService;
import com.gizwits.lease.util.DateUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 订单分析统计表 服务实现类
 * </p>
 *
 * @author gagi
 * @since 2017-07-11
 */
@Service
public class StatOrderServiceImpl implements StatOrderService {

    @Autowired
    private OrderBaseDao orderBaseDao;
    @Autowired
    private DeviceDao deviceDao;
    @Autowired
    private SysUserDao sysUserDao;
    @Autowired
    private AgentDao agentDao;
    @Autowired
    private OperatorDao operatorDao;
    @Autowired
    private DeviceLaunchAreaDao deviceLaunchAreaDao;

    @Autowired
    private StatOrderDao statOrderDao;

    protected static final Logger logger = LoggerFactory.getLogger("ORDER_LOGGER");
    private static final List<Integer> statOrderStatusList = Arrays.asList(OrderStatus.PAYED.getCode(),
            OrderStatus.USING.getCode(), OrderStatus.FINISH.getCode(), OrderStatus.REFUNDED.getCode(), OrderStatus.LOSE.getCode(), OrderStatus.FINISHBYSYSUSER.getCode(), OrderStatus.SYS_FINISH.getCode());

    @Override
    public void setDataForStatOrder() {

        Calendar date = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        // 获取最早的订单创建时间
        List<OrderBase> earliestOrders = orderBaseDao.selectList(new QueryWrapper<OrderBase>().orderByAsc("ctime").last("limit 1"));
        if (earliestOrders.isEmpty()) {
            logger.info("<=============没有订单，不需要统计setDataForStatOrder===============>");
            return;
        } else {
            // 查看是否统计过
            if (statOrderDao.selectCount(null) > 0) {
                // 如果统计过，那么检查最近一个月是否有统计
                date.add(Calendar.MONTH, -1);
            } else {
                // 如果没统计过，那么从最早开始统计
                date.setTime(earliestOrders.get(0).getCtime());
            }
        }
        DateUtil.getDayStartTime(date);
        DateUtil.getDayStartTime(today);
        logger.info("===============订单统计today" + DateKit.getTimestampString(DateUtil.getDayStartTime(today).getTime()));
        //逐日统计
        for (; date.before(today); date.add(Calendar.DATE, 1)) {
            Date dateStartTime = date.getTime();
            Calendar c = date;
            c.add(Calendar.DATE, 1);
            Date dateEndTime = c.getTime();
            if (this.statRecordExist(dateStartTime)) {
                logger.info("==================={}已统计过，不需要再次统计", DateKit.getTimestampString(dateStartTime));
                continue;
            }
            logger.info("===============订单统计开始" + DateKit.getTimestampString(dateStartTime));
            logger.info("===============dateEndTime" + DateKit.getTimestampString(dateEndTime));
            // 查找当天里，产生过订单的设备，及其当时的归属者。
            // 如果当天执行过重新分配，则可能存在一个设备对应多个归属者，这时候要分开统计。
            List<StatOrder> distinctList = statOrderDao.getDistinctFromOrder(dateStartTime, dateEndTime, statOrderStatusList);
            for (StatOrder statOrder : distinctList) {
                this.setDataForStatByDevice(dateStartTime, statOrder.getSno(), statOrder.getLaunchAreaId(), statOrder.getSysUserId());
            }
        }
    }

    private boolean statRecordExist(Date ctime) {
        QueryWrapper<StatOrder> wrapper = new QueryWrapper<StatOrder>().apply("date(ctime) = {0}", DateFormatUtils.format(ctime, "yyyy-MM-dd"));
        Integer count = statOrderDao.selectCount(wrapper);
        return count > 0;
    }


    public void setDataForStatByDevice(Date date, String sno, Integer launchAreaId, Integer sysUserId) {
        logger.info("===============订单统计，开始统计设备：{}，投放点：{}，归属者：{}", sno, launchAreaId, sysUserId);
        if (StringUtils.isBlank(sno) || launchAreaId == null || sysUserId == null) {
            logger.info("===============订单统计参数有误");
            return;
        }
        Device device = deviceDao.selectById(sno);
        if (device == null) {
            logger.error("设备{}已被物理删除", sno);
            return;
        }
        DeviceLaunchArea launchArea = deviceLaunchAreaDao.selectById(launchAreaId);
        if (launchArea == null) {
            logger.error("投放点{}已被物理删除", launchAreaId);
            return;
        }
        StatOrder statOrder = new StatOrder();
        // 创建时间
        statOrder.setCtime(date);
        // 设备序列号
        statOrder.setSno(device.getSno());
        // 产品
        statOrder.setProductId(device.getProductId());
        // 投放点
        statOrder.setLaunchAreaId(launchArea.getId());
        // 归属人
        Map<String, Object> map = this.resolveOperatorAndAgent(sysUserId);
        if (!map.containsKey("owner")) return;
        SysUser owner = (SysUser) map.get("owner");
        statOrder.setSysUserId(owner.getId());
        if (map.containsKey("operator")) {
            statOrder.setOperatorId(((Operator) map.get("operator")).getId());
        }
        if (map.containsKey("agent")) {
            statOrder.setAgentId(((Agent) map.get("agent")).getId());
        }

        StatOrder orderAnalysis = statOrderDao.calculateOrderAnalysis(date, sno, launchAreaId, sysUserId, statOrderStatusList);
        // 当日订单数量
        statOrder.setOrderCount(orderAnalysis.getOrderCount());
        // 当日订单金额
        statOrder.setOrderAmount(orderAnalysis.getOrderAmount() == null ? 0 : orderAnalysis.getOrderAmount());
        // 当日退款数量
        statOrder.setRefundCount(orderAnalysis.getRefundCount());
        // 当日退款金额
        statOrder.setRefundAmount(orderAnalysis.getRefundAmount() == null ? 0 : orderAnalysis.getRefundAmount());
        // 应收分润金额（已生成分润单的分润金额）
        statOrder.setGeneratedShareAmount(orderAnalysis.getGeneratedShareAmount() == null ? 0 : orderAnalysis.getGeneratedShareAmount());
        // 未生成分润单的订单金额
        statOrder.setUngenerateShareOrderAmount(orderAnalysis.getUngenerateShareOrderAmount() == null ? 0 : orderAnalysis.getUngenerateShareOrderAmount());

        statOrderDao.insert(statOrder);
    }

    private Map<String, Object> resolveOperatorAndAgent(Integer ownerId){
        Map<String, Object> result = new HashMap<>();

        SysUser owner = sysUserDao.selectById(ownerId);
        if(owner == null){logger.error("归属者{}已被删除",ownerId);return result;}
        result.put("owner", owner);
        String[] parentIds = (owner.getTreePath()+owner.getId()).split(",");
        // 根据treePath往上找运营商和代理商
        for (int i = parentIds.length - 1; i >= 0 ; i--) {
            if (result.containsKey("operator") && result.containsKey("agent")) {
                break;
            }

            String parentIdStr = parentIds[i];
            if(StringUtils.isBlank(parentIdStr))continue;
            Integer parentId = Integer.valueOf(parentIdStr);
            // 运营商
            if(!result.containsKey("operator")) {
                QueryWrapper<Operator> operatorWrapper = new QueryWrapper<>();
                operatorWrapper.eq("sys_account_id", parentId);
                Operator operator = operatorDao.selectOne(operatorWrapper);
                if (operator != null) {
                    result.put("operator", operator);
                    continue;
                }
            }
            // 代理商
            if(!result.containsKey("agent")) {
                QueryWrapper<Agent> agentWrapper = new QueryWrapper<>();
                agentWrapper.eq("sys_account_id", parentId);
                Agent agent = agentDao.selectOne(agentWrapper);
                if (agent != null) {
                    result.put("agent", agent);
                    continue;
                }
            }
        }

        return result;
    }
}
