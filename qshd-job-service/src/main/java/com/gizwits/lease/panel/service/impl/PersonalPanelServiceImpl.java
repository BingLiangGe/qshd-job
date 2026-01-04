package com.gizwits.lease.panel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.enums.PanelType;
import com.gizwits.lease.enums.ShowType;
import com.gizwits.lease.panel.dao.PanelDao;
import com.gizwits.lease.panel.dao.PersonalPanelDao;
import com.gizwits.lease.panel.entity.Panel;
import com.gizwits.lease.panel.entity.PersonalPanel;
import com.gizwits.lease.panel.service.PersonalPanelService;
import lombok.Synchronized;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author yinhui
 * @since 2017-07-15
 */
@Service
public class PersonalPanelServiceImpl extends ServiceImpl<PersonalPanelDao, PersonalPanel> implements PersonalPanelService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PersonalPanelServiceImpl.class);

    @Autowired
    private PanelDao panelDao;

    @Autowired
    private PersonalPanelDao personalPanelDao;


    public boolean updateItemValue(Integer sysUserId, Integer moduleItem, String itemValue, String itemOdd, Integer panelType) {

        //该条记录不在personalPanel表里
        if (exist(sysUserId) && !exist(sysUserId, panelType, moduleItem)) {
            //插入该条记录
            addPanelModuleItem(sysUserId, panelType, moduleItem);
        } else if (!exist(sysUserId)) {
            //用户面板表中没有数据，则初始化
            init(sysUserId);
        }

        return updateItem(sysUserId, panelType, moduleItem, itemValue, itemOdd);
    }

    @Override
    public boolean updateDataItemValue(Integer sysUserId, Integer moduleItem, String itemValue, String itemOdd) {
        return updateItemValue(sysUserId, moduleItem, itemValue, itemOdd, PanelType.DATA.getCode());
    }
    private boolean updateItem(Integer sysUserId, Integer panelType, Integer moduleItem, String itemValue, String itemOdd) {
        Panel panel = resolvePanel(panelType, moduleItem);
        if (Objects.nonNull(panel)) {
            PersonalPanel personalPanel = resolvePersonalPanel(sysUserId, panel.getId());
            if (Objects.nonNull(personalPanel)) {
                personalPanel.setItemValue(itemValue);
                personalPanel.setItemOdd(itemOdd);
                personalPanel.setUtime(new Date());
                return updateById(personalPanel);
            }
        }
        return false;
    }

    @Synchronized
    private void init(Integer sysUserId) {
        if (exist(sysUserId)) {
            return;
        }

        List<Panel> panels = panelDao.selectList(null);
        List<PersonalPanel> personalPanels = new LinkedList<>();
        panels.forEach(panel -> {
            PersonalPanel personalPanel = panelToPersonalPanel(sysUserId, panel);
            personalPanels.add(personalPanel);
        });
        saveBatch(personalPanels);
    }

    private void addPanelModuleItem(Integer sysUserId, Integer panelType, Integer moduleItem) {
        Panel panel = resolvePanel(panelType, moduleItem);
        if (Objects.nonNull(panel)) {
            PersonalPanel personalPanel = panelToPersonalPanel(sysUserId, panel);
            personalPanelDao.insert(personalPanel);
        }
    }

    private PersonalPanel panelToPersonalPanel(Integer sysUserId, Panel panel) {
        List<Integer> defaultDisplayPanelItemIds = Arrays.asList(SysConfigUtils.get(CommonSystemConfig.class).getDefaultDisplayPanelItem());
        PersonalPanel personalPanel = new PersonalPanel();
        personalPanel.setCtime(new Date());
        personalPanel.setPanelId(panel.getId());
        personalPanel.setUserId(sysUserId);
        personalPanel.setSort(panel.getSort());
        //1.显示，0.不显示
        personalPanel.setIsShow(defaultDisplayPanelItemIds.contains(panel.getId()) ? ShowType.DISPLAY.getCode() : ShowType.HIDDEN.getCode());
        return personalPanel;
    }

    private boolean exist(Integer sysUserId) {
        return personalPanelDao.selectCount(new QueryWrapper<PersonalPanel>().eq("user_id", sysUserId)) > 0;
    }

    private boolean exist(Integer sysUserId, Integer panelType, Integer moduleItem) {
        Panel panel = resolvePanel(panelType, moduleItem);
        return Objects.nonNull(panel) && Objects.nonNull(resolvePersonalPanel(sysUserId, panel.getId()));
    }

    private Panel resolvePanel(Integer panelType, Integer moduleItem) {
        Panel panel = panelDao.selectOne(new QueryWrapper<Panel>().eq("type", panelType).eq("module_item", moduleItem));
        if (Objects.isNull(panel)) {
            LOGGER.error("type={},module_item={}的记录不存在", panelType, moduleItem);
        }
        return panel;
    }

    private PersonalPanel resolvePersonalPanel(Integer sysUserId, Integer panelId) {
        return personalPanelDao.selectOne(new QueryWrapper<PersonalPanel>().eq("user_id", sysUserId).eq("panel_id", panelId));
    }
}
