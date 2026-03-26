package com.rosino.cm.effi.layer.service.metric;

import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleItemDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricRoleItemVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleItemDO;
import com.rosino.cm.effi.layer.service.BaseService;

import java.util.List;

/**
 * 角色-指标关联 Service
 *
 * @author jiying
 * @since 2026-03-19
 */
public interface MetricRoleItemService extends BaseService<MetricRoleItemDO> {

    /**
     * 根据角色类型查询指标清单（含指标完整信息）
     */
    List<MetricRoleItemVO> listByRoleType(String roleType);

    /**
     * 批量保存角色-指标关联（增删改一次性提交）
     */
    void batchSave(String roleType, List<MetricRoleItemDTO> items);

}
