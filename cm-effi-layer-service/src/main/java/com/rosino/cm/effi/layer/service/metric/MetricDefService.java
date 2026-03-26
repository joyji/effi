package com.rosino.cm.effi.layer.service.metric;

import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricDefDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MetricDefPageDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricDefVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricDefDO;
import com.rosino.cm.effi.layer.service.BaseService;

import java.util.List;

/**
 * 指标定义 Service
 *
 * @author jiying
 * @since 2026-03-19
 */
public interface MetricDefService extends BaseService<MetricDefDO> {

    /**
     * 分页查询指标定义
     */
    PageResult<MetricDefVO> page(MetricDefPageDTO pageDTO);

    /**
     * 查询所有指标定义（用于下拉选择）
     */
    List<MetricDefVO> listAll();

    /**
     * 根据ID查询指标定义
     */
    MetricDefVO getById(Long id);

    /**
     * 创建指标定义
     */
    Long create(MetricDefDTO dto);

    /**
     * 更新指标定义
     */
    void update(MetricDefDTO dto);

    /**
     * 删除指标定义（软删除）
     */
    void delete(Long id);

}
