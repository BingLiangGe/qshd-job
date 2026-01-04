package com.gizwits.lease.redis;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.gizwits.boot.config.GizwitsBootConfig;
import com.gizwits.boot.exceptions.SystemException;
import com.gizwits.lease.device.entity.DeviceCabinetLowBaterryInfo;
import com.gizwits.lease.product.dao.ProductDao;
import com.gizwits.lease.product.entity.Product;
import com.gizwits.lease.station.entity.StationUser;
import org.apache.commons.lang.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * Created by kufufu on 2017/4/1.
 */
@SuppressWarnings("unchecked")
@Service
public class RedisService {

    @Resource(name = "redisTemplate")
    private RedisTemplate redisTemplate;

    @Autowired
    private GizwitsBootConfig gizwitsBootConfig;

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);
    private static final int LOCK_AUTO_EXPIRE_TIME_SECOND = 40;
    private static final int LOCK_FORCE_CLEAR_TIME_MINUTE = 10;

    private final static String CURRENT_ONLINE_STATUS_PREFIX = "_CURRENT_ONLINE_STATUS_";
    private final static String CURRENT_DATA_STATUS_PREFIX = "_CURRENT_DATA_STATUS_";
    private final static String ORDER_STATUS_PREFIX = "_ORDER_STATUS_";
    private final static String PRODUCT_DATA_PREFIX = "_PRODUCT_DATA_";
    private final static String ACCESS_TOKEN_PREFIX = "_ACCESS_TOKEN_";
    private final static String WX_CONFIG_PREFIX = "_WX_CONFIG_";
    private final static String WX_USER_INFO_ACCESS_TOKEN_PREFIX = "_WX_USER_INFO_ACCESS_TOKEN_PREFIX_";//微信获取用户信息开放接口AccessToken,不同于微信其他接口的AccessToken
    private final static String WX_USER_INFO_REFRESH_TOKEN_PREFIX = "_WX_USER_INFO_REFRESH_TOKEN_PREFIX_";//微信获取用户信息开放接口AccessToken,用于获取新的AccessToken,有效期30天
    private final static String JSAPI_TICKET_PREFIX = "_JSAPI_TICKET_";
    private final static String GIZWITS_ACCESS_TOKEN_PREFIX = "_GIZWITS_ACCESS_TOKEN_PREFIX_";
    private final static String GIZWITS_USER_TOKEN_PREFIX = "_GIZWITS_USER_TOKEN_PREFIX_";//机智云UserToken
    private final static String DEVICE_LOCK_BY_ORDER = "_DEVICE_LOCK_BY_ORDER_";//用户下单锁定设备,防止其他人下单
    private final static String DEVICE_CONTROL_COMMAND_PREFIX = "_DEVICE_CONTROL_COMMAND_PREFIX_";//用户通过后台下发指令时,如果设备离线,暂时缓存下发的指令,等设备上线的时候立刻下发指令
    private final static String PRODUCT_STATUS_COMMAND_PREFIX = "_PRODUCT_STATUS_COMMAND_PREFIX_";//产品状态指令
    private final static String PRODUCT_MONIT_DATAPOINT_PREFIX = "_PRODUCT_MONIT_DATAPOINT_PREFIX_";//产品要监控变动的数据点
    private final static String USER_TOKEN = "_USER_TOKEN_";
    private final static String UID = "_UID_";
    private final static String APP_USER_TOKEN = "_APP_USER_TOKEN_";
    private final static String APP_USERID_TOKEN = "_APP_USERID_TOKEN_";
    private final static String WX_OPENID_ = "WX_OPENID_";
    private final static String APP_USERID = "_APP_USERID";

    private final static String DEVICE_CLOCK_CORRECT = "_DEVICE_CLOCK_CORRECT_";
    private final static String PICTURE_CODE = "PICTURE_CODE";
    private final static String REGISTER_MESSAGE_CODE = "REGISTER_MESSAGE_CODE";
    private final static String FORGET_MESSAGE_CODE = "FORGET_MESSAGE_CODE";
    private final static String ADMIN_MESSAGE_CODE = "ADMIN_MESSAGE_CODE";
    private final static String BIND_MESSAGE_CODE = "_BIND_MESSAGE_CODE_";
    private final static String CHANGE_MESSAGE_CODE = "CHANGE_MESSAGE_CODE";
    private final static String ORDER_LEASING_REMINDING = "_ORDER_LEASING_REMINDING_";//订单消息推送

    private static final String WX_CARD_API_TICKET_PREFIX = "WX_CARD_TICKET_"; // 微信卡券API ticket
    private static final String WX_CARD_SYNC = "WX_CARD_SYNC"; // 微信卡券同步状态
    private static final String WX_CARD_DETAIL_PREFIX = "WX_CARD_DETAIL_"; // 微信卡券详情

    private static final String BOLIWEI_CTRL_REPLY = "BOLIWEI_CTRL_REPLY"; // 博力威租借指令回复
    private static final String BOLIWEI_CTRL_STATE = "BOLIWEI_CTRL_STATE_"; // 博力威指令执行状态
    private static final String BOLIWEI_DOOR = "BOLIWEI_DOOR"; // 博力威的门
    private static final String BOLIWEI_FAULT_DOOR_OP_CONFIG_R = "FAULT_DOOR_OP_CONFIG_R";//设置故障仓缓存
    private static final String BOLIWEI_CABINET_BIND_USER_COUNT = "CABINET_BIND_USER_COUNTS";
    private static final String QSHD_TIMER_QUERY = "QSHD_TIMER_QUERY";
    private static final String QSHD_CABINET_LOWBATTERY = "QSHD_CABINET_LOWBATTERY_";
    private static final String QSHD_OPEN_DOOR_TIME = "QSHD_OPEN_DOOR_TIME";

    private static final String DMS_BATTERY_CABINET = "DMS_BATTERY_CABINET"; //DMS电池缓存

    private static final String DMS_BATCH_NUMBER = "DMS_BATCH_NUMBER"; //DMS批次存储


    private static final String QSHD_CABINET_PRE_ORDER = "QSHD_CABINET_ORDER";
    private static final String QSHD_CABINET_CTRL_USER = "QSHD_CABINET_CTRL_USER_";
    //PIN码缓存
    private static final String QSHD_CABINET_PIN = "CABINET_USER_PIN_";

    private final static String DMS_APP_USER_TOKEN = "DMS_QSHD_APP_USER_TOKEN";
    private final static String DMS_SYS_USER_TOKEN = "DMS_QSHD_SYS_USER_TOKEN";

    private static final String QSHD_CABINET_PASSWORD = "CABINET_LOGIN_PASSWORD";

    private static final String CABINET_LOG_UUID = "CABINET_LOG_UUID";

    private static final String QSHD_CABINET2_HOSTADDRESS = "QSHD_CABINET2_HOSTADDRESS";
    //2.0柜子缓存上报心跳包
    private static final String QSHD_CABINET2_HEARTBEAT = "QSHD_CABINET2_HEARTBEAT";

    private static final String CABINET_OFFLINE_HIGHT = "CABINET_HIGHOFFLINEFREQUENCY_WARNING";

//    private static final String CABINET_WARNING = "CABINET_WARNING"; //柜子预警


    private static final String QSHD_CABINET2_DOOR_CODED = "QSHD_CABINET2_DOOR_CODED"; //缓存柜子是否进行了仓门编码

    private static final String CABINET_QRCODEORDER_STATUS = "CABINET_QRCODEORDER_STATUS"; //缓存柜子二维码换电二维码的状态


    private final static String STATION_APP_USER_TOKEN = "STATION_QSHD_APP_USER_TOKEN";

    /**
     * 站长登录、注册验证码缓存
     */
    private final static String STATION_MESSAGE_CODE = "_STATION_MESSAGE_CODE_";
    /**
     * 电池告警配置缓存
     */
    private final static String WARNING_BATTERY_EARLY_CONFIG = "WARNING_BATTERY_EARLY_CONFIG";
    private final static String WARNING_BATTERY_DEVICE = "WARNING_BATTERY_DEVICE";
    /**
     * 手机验证码
     */
    private final static String MOBILE_CODE_PREFIX = "MOBILE_CODE_";
    /**
     * 缓存柜子无电池时间
     */
    private final static String CABINE_NO_BATTERY_TIME = "CABINE_NO_BATTERY_TIME_";


    private static final String CABINET2_IP_ADDRESS = "CABINET2_IP_ADDRESS";

    private static final String CABINET2_RSSI = "CABINET2_RSSI";//柜子信号强度

    private static final String REQUEST_QRCODE_USERID = "REQUEST_QRCODE_USERID";//柜子信号强度

    private static final String CABINET_REPORT_BAR_CHIP_HIGHEST_TEMPERTURE = "CABINET_REPORT_BAR_CHIP_HIGHEST_TEMPERTURE";//柜子信号强度

    private static final String MEI_TUAN_CHANGE_STATE = "MEI_TUAN_CHANGE_STATE_";   // 美团换电状态存储

    private static final String MEI_TUAN_CHANGE_RESULT = "MEI_TUAN_CHANGE_RESULT_";   // 美团换电结果

    private static final String MEI_TUAN_ORDER = "MEI_TUAN_ORDER_";   //缓存美团订单与骑士订单对应关系

    private final static String DMS_USER_ID_TOKEN = "DMS_USER_ID_TOKEN";

    private static final String CABINET_HEART = "CABINET_HEART_DATA";

    private final static String REFUND_RESULT = "REFUND_RESULT";

    @Autowired
    private ProductDao productDao;


    /**
     * 故障仓门禁用启用状态回应结果缓存
     *
     * @param mac
     * @param doorIndex
     * @param EnableStatus DeviceCabinetDoorEnableStatus.java //禁用状态 0 = 启用 1 = 禁用
     */
    public void cacheFaultDoorOpConfigRCommand(String mac, Integer doorIndex, Integer EnableStatus) {
        logger.info("故障仓门禁用启用状态回应结果缓存|mac={}|idx={}|enabale={}",mac,doorIndex,EnableStatus);
        if (StringUtils.isEmpty(mac) || Objects.isNull(doorIndex) || Objects.isNull(EnableStatus)) {
            return;
        }
        redisTemplate.opsForHash().put(BOLIWEI_FAULT_DOOR_OP_CONFIG_R, mac + "_" + doorIndex, EnableStatus);
    }

    /**
     * 获取故障仓门禁用启用状态回应结果缓存
     *
     * @param mac
     * @param doorIndex DeviceCabinetDoorEnableStatus.java //禁用状态 0 = 启用 1 = 禁用
     */
    public Integer getFaultDoorOpConfigRCommand(String mac, Integer doorIndex) {
        if (StringUtils.isEmpty(mac) || Objects.isNull(doorIndex)) {
            return null;
        }
        Object result = null;
        result = redisTemplate.opsForHash().get(BOLIWEI_FAULT_DOOR_OP_CONFIG_R, mac + "_" + doorIndex);
        if (result == null) {
            return null;
        }
        return Integer.valueOf(result.toString());
    }


    public boolean containsProductStatusCommand(String productKey, String status) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(status)) {
            return false;
        }
        return redisTemplate.opsForHash().hasKey(PRODUCT_STATUS_COMMAND_PREFIX, productKey + "_" + status);
    }

/***********************************************************/
/****************** Gizwits UserToken 相关*****************/
    /***********************************************************/
    public void cacheGizwitsUserToken(String productKey, String token, long expire) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(token))
            return;
        redisTemplate.opsForValue().set(GIZWITS_USER_TOKEN_PREFIX + productKey, token, expire, TimeUnit.SECONDS);
    }

    public String getGizwitsUserToken(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return null;
        Object result = redisTemplate.opsForValue().get(GIZWITS_USER_TOKEN_PREFIX + productKey);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }



/***********************************************************/
/****************** Gizwits AccessToken 相关*****************/
    /***********************************************************/
    public void cacheGizwitsAccessToken(String productKey, String token, long expire) {
        if (StringUtils.isEmpty(productKey) || StringUtils.isEmpty(token))
            return;
        redisTemplate.opsForValue().set(GIZWITS_ACCESS_TOKEN_PREFIX + productKey, token, expire, TimeUnit.SECONDS);
    }

    public String getGizwitsAccessTokenPrefix(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return null;
        Object result = redisTemplate.opsForValue().get(GIZWITS_ACCESS_TOKEN_PREFIX + productKey);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public boolean removeGizwitsAccessToken(String productKey) {
        if (StringUtils.isEmpty(productKey))
            return false;
        if (redisTemplate.opsForValue().get(GIZWITS_ACCESS_TOKEN_PREFIX + productKey) != null) {
            redisTemplate.delete(GIZWITS_ACCESS_TOKEN_PREFIX + productKey);
            return true;
        }
        return false;
    }



/***********************************************************/
/****************** Product 产品相关*************************/
    /***********************************************************/
    public void cacheProductData(String productKey, String jsonData) {
        if (StringUtils.isEmpty(productKey) || jsonData == null)
            return;
        redisTemplate.opsForHash().put(PRODUCT_DATA_PREFIX, productKey, jsonData);
    }

    public boolean containsProductData(String productKey) {
        if (StringUtils.isEmpty(productKey)) {
            return false;
        }
        return redisTemplate.opsForHash().hasKey(PRODUCT_DATA_PREFIX, productKey);
    }

    public String getProductData(String productKey) {
        if (StringUtils.isEmpty(productKey)) {
            return null;
        }
        String result = null;
        if (containsProductData(productKey)) {
            result = redisTemplate.opsForHash().get(PRODUCT_DATA_PREFIX, productKey).toString();
        }
        if (StringUtils.isEmpty(result)) {
            //从数据库取
            Product product = productDao.selectOne(new QueryWrapper<Product>().eq("gizwits_product_key", productKey));
            if (Objects.nonNull(product)) {
                result = JSONObject.toJSONString(product);
                cacheProductData(productKey, result);
            }
        }
        return result;
    }

    public JSONObject getDeviceCurrentStatus(String productKey, String mac) {
        if (redisTemplate.opsForHash().hasKey(CURRENT_DATA_STATUS_PREFIX, productKey + "_" + mac)) {
            return JSONObject.parseObject(redisTemplate.opsForHash().get(CURRENT_DATA_STATUS_PREFIX, productKey + "_" + mac).toString());
        }
        return null;
    }


    public JSONObject getDoors(String mac) {
        Object o = redisTemplate.opsForHash().get(BOLIWEI_DOOR, mac);
        return o == null ? null : JSONObject.parseObject(o.toString());
    }

    /**
     * 锁
     */

    public <T> T lock(Class objectClass, Object objectId, Callable<T> callable) {
        String resId = generateLockId(objectClass, objectId);
        boolean isLocked = false;
        try {
            if (lock(resId, true)) {
                isLocked = true;
                return callable.call();
            } else {
                logger.error("【Redis】 获取锁失败：{}", resId);
            }
        } catch (Exception e) {
            if (e instanceof SystemException) {
                throw (SystemException) e;
            } else if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            } else {
                logger.error("【Redis】 在拿着锁" + resId + "的时候，执行失败", e);
            }
        } finally {
            //解锁
            if (isLocked) {
                try {
                    unlock(resId);
                } catch (Exception e) {
                    logger.error("【Redis】 解除锁" + resId + "失败", e);
                }
            }
        }
        return null;
    }

    public boolean lock(String resId, boolean autoRelease, int expireInSeconds, int forceClearInMinutes) {
        if (expireInSeconds <= 0)
            expireInSeconds = LOCK_AUTO_EXPIRE_TIME_SECOND;
        if (forceClearInMinutes <= 0)
            forceClearInMinutes = LOCK_FORCE_CLEAR_TIME_MINUTE;
        return tryLock(resId, autoRelease, expireInSeconds, forceClearInMinutes, 3);
    }

    public boolean lock(String resId, boolean autoRelease) {
        return lock(resId, autoRelease, LOCK_AUTO_EXPIRE_TIME_SECOND, LOCK_FORCE_CLEAR_TIME_MINUTE);
    }

    private boolean tryLock(String resId, boolean autoRelease, int expireInSeconds, int forceClearInMinutes, int tryTimes) {
        if (tryTimes < 1) return false;
        final String lockId = RandomStringUtils.randomAlphabetic(10);
        return newTryLock(resId, autoRelease, expireInSeconds, forceClearInMinutes, tryTimes, lockId);
    }

    private boolean newTryLock(String resId, boolean autoRelease, int expireInSeconds, int forceClearInMinutes, int tryTimes, final String lockId) {
        final String RESID = resId;
        final int EXPIREINSECONDS = expireInSeconds;
        boolean suc = false;
        if (autoRelease) {
            List<Object> results = (List) redisTemplate.execute(new SessionCallback() {
                @Override
                public Object execute(RedisOperations redisOperations) throws DataAccessException {
                    redisOperations.multi();
                    redisOperations.opsForValue().setIfAbsent(RESID, buildLockValue(lockId));
                    redisOperations.expire(RESID, EXPIREINSECONDS, TimeUnit.SECONDS);
                    return redisOperations.exec();
                }
            });
            if (results.size() != 2) return false;
            suc = (Boolean) results.get(0);
        } else {
            suc = redisTemplate.opsForValue().setIfAbsent(resId, buildLockValue(lockId));
        }
        if (!suc) {
            Object lockVal = redisTemplate.opsForValue().get(resId);
            if (isLockIdExpired(lockVal, forceClearInMinutes)) {
                redisTemplate.delete(resId);
                return tryLock(resId, autoRelease, expireInSeconds, forceClearInMinutes, --tryTimes);
            }
        }
        return suc;
    }

    private static String buildLockValue(String lockId) {
        long timeInMinutes = new Date().getTime();
        timeInMinutes = timeInMinutes / (60 * 1000);
        String lockVal = lockId + "_" + timeInMinutes;
        return lockVal;
    }

    private static boolean isLockIdExpired(Object val, int forceClearInMinutes) {
        String text = getLockValue(val);
        if (text == null) return false;
        String parts[] = text.split("_");
        if (parts.length != 2) return true;
        long timeInMinutes = 0;
        try {
            timeInMinutes = Long.parseLong(parts[1]);
        } catch (NumberFormatException e) {
            logger.warn("redis-lock-id format is wrong!,text is {}", text);
            return true;
        }
        long nowInMinutes = new Date().getTime() / (60 * 1000);
        if (nowInMinutes - timeInMinutes > forceClearInMinutes) { // 10分钟都还没有释放锁，需要强制释放
            return true;
        }
        return false;
    }

    private static String getLockValue(Object val) {
        if (val == null) return null;
        if (!(val instanceof String)) return null;
        String text = (String) val;
        return text;
    }


    public boolean unlock(String resId) {
        redisTemplate.delete(resId);
        return true;
    }

    public String generateLockId(Class objectClass, Object objectId) {
        return objectClass.getSimpleName() + "_" + objectId.toString();
    }


    /**
     * 柜子低电池补仓提醒缓存
     *
     * @param cabinetMac 键
     * @return
     * @author micheal.chen
     */
    public boolean cachelowBatteryCabinetMsgExpire(String cabinetMac) {
        try {
            if (cabinetMac != null) {
                redisTemplate.opsForValue().set("lowBatWarnCabinet" + cabinetMac, "yes", 1L, TimeUnit.HOURS);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public DeviceCabinetLowBaterryInfo getDeviceCabinetLowBaterry(String cabinetMac) {
        if (StringUtils.isEmpty(cabinetMac)) {
            return null;
        }
        Object result = redisTemplate.opsForHash().get(QSHD_CABINET_LOWBATTERY, cabinetMac);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return JSONObject.parseObject(result.toString(), DeviceCabinetLowBaterryInfo.class);
        }
    }

    public boolean deleteCacheDeviceCabinetLowBaterryInfo(String cabinetMac) {
        if (StringUtils.isEmpty(cabinetMac)) {
            return false;
        }
        return Boolean.valueOf(redisTemplate.opsForHash().delete(QSHD_CABINET_LOWBATTERY, cabinetMac).toString());

    }



    public String getCabinet2HostAddress(String cabinetMac) {
        if (StringUtils.isEmpty(cabinetMac)) {
            return null;
        }
        Object result = null;
        if (redisTemplate.opsForHash().hasKey(QSHD_CABINET2_HOSTADDRESS, cabinetMac)) {
            result = redisTemplate.opsForHash().get(QSHD_CABINET2_HOSTADDRESS, cabinetMac);
        }
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return result.toString();
        }
    }

    public StationUser getStationAppUser(String token) {
        if (StringUtils.isEmpty(token)) {
            return null;
        }
        Object result = redisTemplate.opsForValue().get(STATION_APP_USER_TOKEN + token);
        if (StringUtils.isEmpty(result)) {
            return null;
        } else {
            return JSONObject.parseObject(result.toString(), StationUser.class);
        }
    }

    public boolean containWarningEarlyCofig(String key) {
        if (StringUtils.isEmpty(key))
            return false;
        return redisTemplate.opsForHash().hasKey(WARNING_BATTERY_EARLY_CONFIG, key);
    }

    /**
     * 2.0 柜子ack 机制
     *
     * @param cabinetMac
     * @param ts
     * @param cabinetAndrProtocolType
     * @return
     */
    public String getCacheCommandAck(String cabinetMac, String ts, String cabinetAndrProtocolType) {
        if (StringUtils.isEmpty(cabinetMac) || StringUtils.isEmpty(ts) || StringUtils.isEmpty(cabinetAndrProtocolType)) {
            return "";
        }
        Object result = redisTemplate.opsForValue().get(cabinetMac + ts + cabinetAndrProtocolType);
        if (StringUtils.isEmpty(result)) {
            return "";
        } else {
            return result.toString();
        }
    }

    public String getRefundeResult(String refundChargeOrderNo) {
        if (StringUtils.isEmpty(refundChargeOrderNo) || Objects.isNull(refundChargeOrderNo)) {
            return null;
        }
        Object data = redisTemplate.opsForValue().get(REFUND_RESULT + refundChargeOrderNo);
        if (data == null) {
            return null;
        }
        return data.toString();
    }
}
