package com.gizwits.lease.enums;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Enum - 逾期记录发送短信类型
 *
 * @author zhousy
 * @date 2020/7/24
 */
public enum OverdueRecordType {

    FALSE(0, "未发送"),
    SMS(1, "已发送");  // 电池已归还 //短信已发

    private Integer code;

    private String desc;

    private static Map<Integer, String> codeToDesc;

    static {
        codeToDesc = Arrays.stream(OverdueRecordType.values()).collect(Collectors.toMap(item -> item.code, item -> item.desc));
    }

    OverdueRecordType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public static String getDesc(Integer code) {
        return codeToDesc.get(code);
    }
}
