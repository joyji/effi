package com.rosino.cm.effi.layer.service.metric;

import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricSchemePublishDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeDetailVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricSchemeDO;
import com.rosino.cm.effi.layer.service.BaseService;

/**
 * 指标方案版本 Service
 *
 * @author jiying
 * @since 2026-03-19
 */
public interface MetricSchemeService extends BaseService<MetricSchemeDO> {

    /**
     * 发布方案（从 role_items 生成快照）
     */
    Long publish(MetricSchemePublishDTO dto);

    /**
     * 根据角色类型获取最新已发布方案
     */
    MetricSchemeVO getLatestByRoleType(String roleType);

    /**
     * 根据ID查询方案详情（含明细）
     */
    MetricSchemeDetailVO getDetailById(Long id);

    /**
     * 分页查询方案列表
     */
    PageResult<MetricSchemeVO> page(String roleType, Integer pageNo, Integer pageSize);

}
