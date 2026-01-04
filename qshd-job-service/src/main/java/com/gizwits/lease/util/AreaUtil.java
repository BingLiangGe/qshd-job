package com.gizwits.lease.util;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang.StringUtils;

/**
 * @author yuqing
 * @date 2018-04-18
 */
public class AreaUtil {

    public static String cutSuffix(String area) {
        return  area.endsWith("省") || area.endsWith("市") ? area.substring(0, area.length() - 1) : area;
    }

    public static QueryWrapper wrapLike(QueryWrapper wrapper, String province, String city) {
        if (StringUtils.isBlank(province) || StringUtils.isBlank(city)) return wrapper;
//        return wrapper.like("province", cutSuffix(province), SqlLike.RIGHT).like("city", cutSuffix(city), SqlLike.RIGHT);

        wrapper.likeRight("province", cutSuffix(province));
        wrapper.likeRight("city", cutSuffix(city));

        return wrapper;
    }
}
