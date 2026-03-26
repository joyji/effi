package com.rosino.cm.effi.layer.service.metric;

import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricRoleVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleDO;
import com.rosino.cm.effi.layer.service.BaseService;

import java.util.List;

/**
 * 指标角色 Service
 *
 * @author jiying
 * @since 2026-03-19
 */
public interface MetricRoleService extends BaseService<MetricRoleDO> {

    /**
     * 查询所有角色
     */
    List<MetricRoleVO> listAll();

    /**
     * 根据ID查询角色
     */
    MetricRoleVO getById(Long id);

    /**
     * 创建角色
     */
    Long create(MetricRoleDTO dto);

    /**
     * 更新角色
     */
    void update(MetricRoleDTO dto);

    /**
     * 删除角色（软删除）
     */
    void delete(Long id);

}
