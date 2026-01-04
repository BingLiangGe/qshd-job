package com.gizwits.lease.device.service;

/**
 * 故障仓操作记录
 */
public interface IOperationRecordService{

    /**
     * 每天故障电池数
     * @param time
     * @return
     */
    Integer getFault(String time);

}
