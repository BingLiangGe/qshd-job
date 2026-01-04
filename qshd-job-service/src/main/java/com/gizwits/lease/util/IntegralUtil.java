package com.gizwits.lease.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.utils.SpringUtils;
import com.gizwits.lease.enums.StrategyKey;
import com.gizwits.lease.enums.UserMessageType;
import com.gizwits.lease.integral.dao.RecordDao;
import com.gizwits.lease.integral.dao.StrategyDao;
import com.gizwits.lease.integral.dao.TitleDao;
import com.gizwits.lease.integral.entity.Record;
import com.gizwits.lease.integral.entity.Strategy;
import com.gizwits.lease.integral.entity.Title;
import com.gizwits.lease.user.dao.UserDao;
import com.gizwits.lease.user.dao.UserMessageDao;
import com.gizwits.lease.user.entity.User;
import com.gizwits.lease.user.entity.UserMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Objects;


public class IntegralUtil {

    private static Logger logger = LoggerFactory.getLogger(IntegralUtil.class);

    private static UserDao userDao = SpringUtils.getBean(UserDao.class);

    private static StrategyDao strategyDao = SpringUtils.getBean(StrategyDao.class);

    private static RecordDao recordDao = SpringUtils.getBean(RecordDao.class);

    private static TitleDao titleDao = SpringUtils.getBean(TitleDao.class);

    private static UserMessageDao userMessageDao = SpringUtils.getBean(UserMessageDao.class);

    /**
     * 根据积分策略 生成 积分记录
     * @param key 策略枚举键值
     * @param userId    用户id
     */
    public static void createIntegralRecords(Integer key,Integer userId,Integer score) throws IOException {
        User user = userDao.selectById(userId);
        if(Objects.nonNull(user)){   // 修复定时任务执行报空错误

            Strategy strategy = strategyDao.selectOne(new QueryWrapper<Strategy>().eq("strategy_key",key));
            Record record = null;
            if(Objects.nonNull(score)){
                strategy.setScore(score);
            }
            switch(strategy.getCycle()){
                case 1:
                    record = recordDao.selectOne(new QueryWrapper<Record>().eq("user_id",userId).eq("strategy_key",key));
                    if(Objects.isNull(record)){
                        createRecord(user,strategy,key);
                    }
                    break;
                case 2:
                    LocalDateTime min = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
                    LocalDateTime max = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
                    Date minDate = Date.from(min.atZone(ZoneId.systemDefault()).toInstant());   //当天最小时间
                    Date maxDate = Date.from(max.atZone(ZoneId.systemDefault()).toInstant());   //当天最大时间
                    record = recordDao.selectOne(new QueryWrapper<Record>()
                            .eq("user_id",userId)
                            .eq("strategy_key",key)
                            .between("ctime",minDate,maxDate));
                    if(Objects.isNull(record)){
                        createRecord(user,strategy,key);
                    }
                    break;
                case 3:
                    createRecord(user,strategy,key);
                    break;
                default:
                    createRecord(user,strategy,key);
                    break;
            }

        }

    }

    /**
     * 创建积分记录
     * @param user
     * @param strategy
     * @param key
     */
    public static void createRecord(User user,Strategy strategy ,Integer key) throws IOException {
        Integer historyIntegra = user.getHistoryIntegra();
        BigDecimal score = new BigDecimal(strategy.getScore());
        logger.info("用户:{}积分{}进行{}变动:{}",user.getId(),user.getAvailableIntegral(),StrategyKey.getDesc(key),score);
        if(StrategyKey.LOSE.getCode().equals(key) || StrategyKey.BLACKLIST.getCode().equals(key)){
            score = score.negate();
            strategy.setScore(score.intValue());
//            logger.info("========================================黑名单积分:{}",score);
//            logger.info("========================================实体积分值:{}",strategy.getScore());
        }
        if(strategy.getScore() > 0){
            historyIntegra = historyIntegra + strategy.getScore();
        }

        Record record = new Record();
        record.setStrategyKey(key);


        record.setChange(score);
        record.setCtime(new Date());
        record.setPush(0);
        record.setStatus(0);
        record.setUserId(user.getId());
        record.setUserName(user.getNickname());
        // 验证用户是否升级
        if(record.getChange().doubleValue() <= 0){
            record.setTrue(false);
        }else{
            Title title = verificationIntegralLevel(user.getHistoryIntegra());
            Integer lv = title.getLevel();
            Title tt = verificationIntegralLevel(historyIntegra);
            Integer lvv = tt.getLevel();
            if(lvv > lv ){
                record.setTrue(true);
                UserMessage userMessage = new UserMessage();
                userMessage.setCtime(new Date());
                userMessage.setMessage("恭喜升级了");
                userMessage.setStatus(0);
                userMessage.setType(UserMessageType.UPGRADE.getCode());
                userMessage.setUserId(user.getId());
                userMessageDao.insert(userMessage);
            }
        }


        // 用户积分等级升级
//        if(strategy.getScore() > 0){
//            user.setAvailableIntegral(user.getAvailableIntegral()+strategy.getScore());
//        }else {
//            if(user.getAvailableIntegral() > strategy.getScore()){
//                user.setAvailableIntegral(user.getAvailableIntegral()-strategy.getScore());
//            }else {
//                user.setAvailableIntegral(0);
//            }
//        }
        user.setAvailableIntegral(user.getAvailableIntegral()+score.intValue());

        user.setHistoryIntegra(historyIntegra);
        userDao.updateById(user);
        // 保存当前用户总积分
        record.setTotal(user.getAvailableIntegral());
        recordDao.insert(record);

        // 添加消息推送记录
        String message ="用户:"+user.getNickname()+ "操作"+ StrategyKey.getDesc(strategy.getStrategyKey())+" 积分" + record.getChange();

        //推送消息
        UserMessage userMessage = new UserMessage();
        userMessage.setCtime(new Date());
        userMessage.setMessage(message);
        userMessage.setStatus(0);
        userMessage.setType(UserMessageType.COUPON.getCode());
        userMessage.setUserId(user.getId());

        userMessageDao.insert(userMessage);

//        if(score.intValue() != 0){  先注释、商城上线后再开放
//            /**
//             * 同步用户积分
//             **/
//            try {
//                JSONObject synUserPoint = new JSONObject();
//                //把当前服务积分ID带过去
//                synUserPoint.put("qshdPointId", record.getId());
//                //会员id
//                synUserPoint.put("customerId", record.getUserId());
//                //积分详细-积分名称
//                synUserPoint.put("detail", strategy.getName());
//                //积分类型 1 收入 2支出
//                if(score.intValue()>0){
//                    synUserPoint.put("type", "1");
//                }else{
//                    synUserPoint.put("type", "2");
//                }
//                //商城系统-积分类型\n1 订单使用\n2 订单取消\n3 操作员修改\n4 签到\n5 积分商城使用\n6 邮箱验证 \n7 评论\n
//                //此处前面固定加上“100”用于区别商城自带的积分类型，只要是100开头的就说明是骑士换电服务来的积分
//                synUserPoint.put("sourceType", "100"+String.valueOf(strategy.getStrategyKey()));
//                //积分数量 正数表示增加，负数表示减少
//                synUserPoint.put("point", score.intValue());
//                QshdKafkaProducer synUserPointToShopProducer = (QshdKafkaProducer)SpringUtils.getBean("synUserPointToShopProducer");
//                synUserPointToShopProducer.send(synUserPoint.toJSONString());
//            } catch (Exception e) {
//                logger.error("###synUserInfoToShopProducer 同步 用户积分 至 商城  异常", e);
//            }
//        }

    }

    /**
     * 获取
     * @param historyIntegra
     * @return
     */
    public static Title verificationIntegralLevel(Integer historyIntegra){
        Title title = titleDao.selectOne(new QueryWrapper<Title>()
                .le("minimum_integral",historyIntegra)
                .ge("maximum_integral",historyIntegra));
        return title;
    }

    public static void main(String args[]) throws ParseException, IOException {
        String message = "测试";
//        webSocketService.sendMessage(message);
        Integer key = 12;
        Integer a = -1;
        Integer b = 0;

        if(key.equals(StrategyKey.OVER_RENT.getCode()) ||
                key.equals(StrategyKey.LOSE.getCode()) ||
                key.equals(StrategyKey.RENT_WITHDRAWAL.getCode()) ||
                key.equals(StrategyKey.OVERDUE_INTEGRAL.getCode()) ||
                key.equals(StrategyKey.RENT_BREAK.getCode()) ){
            b = 100-a;
            System.out.println(b);

        }
    }





}
