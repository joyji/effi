package com.rosino.cm.effi.layer.service.metric.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rosino.biz.mit.framework.common.exception.ServerException;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricSchemePublishDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeDetailVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeItemVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricDefDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleItemDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricSchemeDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricSchemeItemDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricDefMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricRoleItemMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricRoleMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricSchemeItemMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricSchemeMapper;
import com.rosino.cm.effi.layer.service.impl.BaseServiceImpl;
import com.rosino.cm.effi.layer.service.metric.MetricSchemeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 指标方案版本 Service 实现
 *
 * @author jiying
 * @since 2026-03-19
 */
@Service
public class MetricSchemeServiceImpl extends BaseServiceImpl<MetricSchemeMapper, MetricSchemeDO> implements MetricSchemeService {

    @Autowired
    private MetricRoleMapper metricRoleMapper;

    @Autowired
    private MetricRoleItemMapper metricRoleItemMapper;

    @Autowired
    private MetricDefMapper metricDefMapper;

    @Autowired
    private MetricSchemeItemMapper metricSchemeItemMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(MetricSchemePublishDTO dto) {
        MetricRoleDO role = metricRoleMapper.selectOne(
                new LambdaQueryWrapper<MetricRoleDO>()
                        .eq(MetricRoleDO::getRoleType, dto.getRoleType())
        );
        
        if (role == null) {
            throw new ServerException(-1, "角色不存在: " + dto.getRoleType());
        }
        
        List<MetricRoleItemDO> roleItems = metricRoleItemMapper.selectList(
                new LambdaQueryWrapper<MetricRoleItemDO>()
                        .eq(MetricRoleItemDO::getRoleId, role.getId())
                        .eq(MetricRoleItemDO::getEnabled, 1)
                        .orderByAsc(MetricRoleItemDO::getDisplayOrder)
        );
        
        if (roleItems.isEmpty()) {
            throw new ServerException(-1, "该角色尚未配置指标，无法发布方案");
        }
        
        Integer nextVersion = this.lambdaQuery()
                .eq(MetricSchemeDO::getRoleType, dto.getRoleType())
                .orderByDesc(MetricSchemeDO::getVersion)
                .last("LIMIT 1")
                .oneOpt()
                .map(s -> s.getVersion() + 1)
                .orElse(1);
        
        String schemeCode = dto.getRoleType() + "_v" + nextVersion;
        
        MetricSchemeDO scheme = new MetricSchemeDO();
        scheme.setSchemeCode(schemeCode);
        scheme.setSchemeName(dto.getSchemeName() != null ? dto.getSchemeName() : 
                role.getRoleName() + "指标方案 v" + nextVersion);
        scheme.setRoleType(dto.getRoleType());
        scheme.setVersion(nextVersion);
        scheme.setStatus("PUBLISHED");
        scheme.setPublishedAt(LocalDateTime.now());
        scheme.setPublishedBy("system");
        scheme.setRemark(dto.getRemark());
        scheme.setCreateTime(LocalDateTime.now());
        scheme.setUpdateTime(LocalDateTime.now());
        
        this.save(scheme);
        
        List<Long> metricDefIds = roleItems.stream()
                .map(MetricRoleItemDO::getMetricDefId)
                .collect(Collectors.toList());
        
        Map<Long, MetricDefDO> metricDefMap = metricDefMapper.selectList(
                new LambdaQueryWrapper<MetricDefDO>()
                        .in(MetricDefDO::getId, metricDefIds)
        ).stream().collect(Collectors.toMap(MetricDefDO::getId, m -> m));
        
        for (MetricRoleItemDO roleItem : roleItems) {
            MetricDefDO metricDef = metricDefMap.get(roleItem.getMetricDefId());
            if (metricDef == null) {
                continue;
            }
            
            MetricSchemeItemDO schemeItem = new MetricSchemeItemDO();
            schemeItem.setSchemeId(scheme.getId());
            schemeItem.setCode(metricDef.getCode());
            schemeItem.setName(metricDef.getName());
            schemeItem.setMetricType(metricDef.getMetricType());
            schemeItem.setEditable(metricDef.getEditable());
            schemeItem.setFieldKey(metricDef.getFieldKey());
            schemeItem.setInputRangeMin(metricDef.getInputRangeMin());
            schemeItem.setInputRangeMax(metricDef.getInputRangeMax());
            schemeItem.setInputRangeStep(metricDef.getInputRangeStep());
            schemeItem.setAllowNull(metricDef.getAllowNull());
            schemeItem.setCalcFormula(metricDef.getCalcFormula());
            schemeItem.setScoreStandard(metricDef.getScoreStandard());
            schemeItem.setCategoryCode(roleItem.getCategoryCode());
            schemeItem.setCategoryName(roleItem.getCategoryName());
            schemeItem.setCategoryTotalWeight(roleItem.getCategoryTotalWeight());
            schemeItem.setWeight(roleItem.getWeight());
            schemeItem.setDisplayOrder(roleItem.getDisplayOrder());
            schemeItem.setCreateTime(LocalDateTime.now());
            schemeItem.setUpdateTime(LocalDateTime.now());
            
            metricSchemeItemMapper.insert(schemeItem);
        }
        
        return scheme.getId();
    }

    @Override
    public MetricSchemeVO getLatestByRoleType(String roleType) {
        MetricSchemeDO scheme = this.lambdaQuery()
                .eq(MetricSchemeDO::getRoleType, roleType)
                .eq(MetricSchemeDO::getStatus, "PUBLISHED")
                .orderByDesc(MetricSchemeDO::getVersion)
                .last("LIMIT 1")
                .one();
        
        if (scheme == null) {
            return null;
        }
        
        MetricSchemeVO vo = new MetricSchemeVO();
        BeanUtils.copyProperties(scheme, vo);
        return vo;
    }

    @Override
    public MetricSchemeDetailVO getDetailById(Long id) {
        MetricSchemeDO scheme = this.getById(id);
        
        if (scheme == null) {
            throw new ServerException(-1, "方案不存在");
        }
        
        List<MetricSchemeItemDO> items = metricSchemeItemMapper.selectList(
                new LambdaQueryWrapper<MetricSchemeItemDO>()
                        .eq(MetricSchemeItemDO::getSchemeId, id)
                        .orderByAsc(MetricSchemeItemDO::getDisplayOrder)
        );
        
        MetricSchemeDetailVO vo = new MetricSchemeDetailVO();
        BeanUtils.copyProperties(scheme, vo);
        
        List<MetricSchemeItemVO> itemVOs = items.stream().map(item -> {
            MetricSchemeItemVO itemVO = new MetricSchemeItemVO();
            BeanUtils.copyProperties(item, itemVO);
            return itemVO;
        }).collect(Collectors.toList());
        
        vo.setItems(itemVOs);
        return vo;
    }

    @Override
    public PageResult<MetricSchemeVO> page(String roleType, Integer pageNo, Integer pageSize) {
        Page<MetricSchemeDO> page = new Page<>(pageNo, pageSize);
        
        LambdaQueryWrapper<MetricSchemeDO> wrapper = new LambdaQueryWrapper<>();
        
        if (roleType != null && !roleType.isEmpty()) {
            wrapper.eq(MetricSchemeDO::getRoleType, roleType);
        }
        
        wrapper.orderByDesc(MetricSchemeDO::getPublishedAt);
        
        IPage<MetricSchemeDO> result = this.page(page, wrapper);
        
        List<MetricSchemeVO> voList = result.getRecords().stream().map(scheme -> {
            MetricSchemeVO vo = new MetricSchemeVO();
            BeanUtils.copyProperties(scheme, vo);
            return vo;
        }).collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal());
    }

}
