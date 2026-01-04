package com.gizwits.lease.panel.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gizwits.lease.panel.entity.PersonalPanel;

/**
 * <p>
 * 服务类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-15
 */
public interface PersonalPanelService extends IService<PersonalPanel> {

    /**
     * 回写数据展示类数据
     *
     * @param sysUserId  系统账号
     * @param moduleItem 数据统计项,参考PanelModuleItemType
     * @param itemValue  统计项对应的值
     * @param itemOdd
     * @return 是否更新成功
     */
    boolean updateDataItemValue(Integer sysUserId, Integer moduleItem, String itemValue, String itemOdd);

}
