package com.rosino.cm.effi.layer.service.metric.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.framework.common.exception.ServerException;
import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleItemDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricRoleItemVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricDefDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleItemDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricDefMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricRoleItemMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricRoleMapper;
import com.rosino.cm.effi.layer.service.impl.BaseServiceImpl;
import com.rosino.cm.effi.layer.service.metric.MetricRoleItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 角色-指标关联 Service 实现
 *
 * @author jiying
 * @since 2026-03-19
 */
@Service
public class MetricRoleItemServiceImpl extends BaseServiceImpl<MetricRoleItemMapper, MetricRoleItemDO> implements MetricRoleItemService {

    @Autowired
    private MetricRoleMapper metricRoleMapper;

    @Autowired
    private MetricRoleItemMapper metricRoleItemMapper;

    @Autowired
    private MetricDefMapper metricDefMapper;

    @Override
    public List<MetricRoleItemVO> listByRoleType(String roleType) {
        MetricRoleDO role = metricRoleMapper.selectOne(
                new LambdaQueryWrapper<MetricRoleDO>()
                        .eq(MetricRoleDO::getRoleType, roleType)
        );
        
        if (role == null) {
            throw new ServerException(-1, "角色不存在: " + roleType);
        }
        
        List<MetricRoleItemDO> items = this.lambdaQuery()
                .eq(MetricRoleItemDO::getRoleId, role.getId())
                .orderByAsc(MetricRoleItemDO::getDisplayOrder)
                .list();
        
        if (items.isEmpty()) {
            return List.of();
        }
        
        List<Long> metricDefIds = items.stream()
                .map(MetricRoleItemDO::getMetricDefId)
                .collect(Collectors.toList());
        
        Map<Long, MetricDefDO> metricDefMap = metricDefMapper.selectList(
                new LambdaQueryWrapper<MetricDefDO>()
                        .in(MetricDefDO::getId, metricDefIds)
        ).stream().collect(Collectors.toMap(MetricDefDO::getId, m -> m));
        
        return items.stream().map(item -> {
            MetricRoleItemVO vo = new MetricRoleItemVO();
            BeanUtils.copyProperties(item, vo);
            
            MetricDefDO metricDef = metricDefMap.get(item.getMetricDefId());
            if (metricDef != null) {
                vo.setMetricCode(metricDef.getCode());
                vo.setMetricName(metricDef.getName());
                vo.setMetricType(metricDef.getMetricType());
                vo.setEditable(metricDef.getEditable());
                vo.setFieldKey(metricDef.getFieldKey());
                vo.setInputRangeMin(metricDef.getInputRangeMin());
                vo.setInputRangeMax(metricDef.getInputRangeMax());
                vo.setInputRangeStep(metricDef.getInputRangeStep());
                vo.setAllowNull(metricDef.getAllowNull());
                vo.setCalcFormula(metricDef.getCalcFormula());
                vo.setScoreStandard(metricDef.getScoreStandard());
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSave(String roleType, List<MetricRoleItemDTO> items) {
        MetricRoleDO role = metricRoleMapper.selectOne(
                new LambdaQueryWrapper<MetricRoleDO>()
                        .eq(MetricRoleDO::getRoleType, roleType)
        );
        
        if (role == null) {
            throw new ServerException(-1, "角色不存在: " + roleType);
        }
        
        // 查询当前已有的关联记录，构建 metricDefId -> DO 映射
        List<MetricRoleItemDO> existingItems = this.lambdaQuery()
                .eq(MetricRoleItemDO::getRoleId, role.getId())
                .list();
        Map<Long, MetricRoleItemDO> existingMap = existingItems.stream()
                .collect(Collectors.toMap(MetricRoleItemDO::getMetricDefId, m -> m));

        // 新请求中的 metricDefId 集合（保持顺序、自动去重）
        Set<Long> newMetricDefIds = items.stream()
                .filter(dto -> dto.getMetricDefId() != null)
                .map(MetricRoleItemDTO::getMetricDefId)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        // 已有但新请求中不包含的记录 → 通过 removeByIds 正确触发逻辑删除
        List<Long> toDeleteIds = existingItems.stream()
                .filter(item -> !newMetricDefIds.contains(item.getMetricDefId()))
                .map(MetricRoleItemDO::getId)
                .collect(Collectors.toList());
        if (!toDeleteIds.isEmpty()) {
            this.removeByIds(toDeleteIds);
        }

        // 遍历新请求：已有的指标关联直接更新，新增的才 INSERT
        int order = 0;
        for (MetricRoleItemDTO itemDTO : items) {
            if (itemDTO.getMetricDefId() == null) {
                continue;
            }
            order++;

            MetricDefDO metricDef = metricDefMapper.selectOne(
                    new LambdaQueryWrapper<MetricDefDO>()
                            .eq(MetricDefDO::getId, itemDTO.getMetricDefId())
            );
            if (metricDef == null) {
                throw new ServerException(-1, "指标定义不存在: " + itemDTO.getMetricDefId());
            }

            int displayOrder = itemDTO.getDisplayOrder() != null ? itemDTO.getDisplayOrder() : order;
            int enabled = itemDTO.getEnabled() != null ? (itemDTO.getEnabled() ? 1 : 0) : 0;

            if (existingMap.containsKey(itemDTO.getMetricDefId())) {
                // 已有记录 → 更新字段，避免 delete+insert 触发唯一约束冲突
                MetricRoleItemDO existingItem = existingMap.get(itemDTO.getMetricDefId());
                existingItem.setCategoryCode(itemDTO.getCategoryCode());
                existingItem.setCategoryName(itemDTO.getCategoryName());
                existingItem.setCategoryTotalWeight(itemDTO.getCategoryTotalWeight());
                existingItem.setWeight(itemDTO.getWeight());
                existingItem.setDisplayOrder(displayOrder);
                existingItem.setEnabled(enabled);
                existingItem.setUpdateTime(LocalDateTime.now());
                this.updateById(existingItem);
            } else {
                // 新记录 → INSERT
                MetricRoleItemDO newItem = new MetricRoleItemDO();
                BeanUtils.copyProperties(itemDTO, newItem);
                newItem.setId(null);
                newItem.setRoleId(role.getId());
                newItem.setDisplayOrder(displayOrder);
                // Boolean -> Integer 显式转换（BeanUtils 无法自动处理类型不匹配）
                newItem.setEnabled(enabled);
                newItem.setCreateTime(LocalDateTime.now());
                newItem.setUpdateTime(LocalDateTime.now());
                metricRoleItemMapper.insert(newItem);
            }
        }
    }

}
