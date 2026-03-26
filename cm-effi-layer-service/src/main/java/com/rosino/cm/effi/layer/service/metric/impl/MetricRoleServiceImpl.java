package com.rosino.cm.effi.layer.service.metric.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.framework.common.exception.ServerException;
import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricRoleVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricRoleDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricRoleMapper;
import com.rosino.cm.effi.layer.service.impl.BaseServiceImpl;
import com.rosino.cm.effi.layer.service.metric.MetricRoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 指标角色 Service 实现
 *
 * @author jiying
 * @since 2026-03-19
 */
@Service
public class MetricRoleServiceImpl extends BaseServiceImpl<MetricRoleMapper, MetricRoleDO> implements MetricRoleService {

    @Override
    public List<MetricRoleVO> listAll() {
        LambdaQueryWrapper<MetricRoleDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MetricRoleDO::getRoleType);
        
        List<MetricRoleDO> list = this.list(wrapper);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public MetricRoleVO getById(Long id) {
        MetricRoleDO entity = this.lambdaQuery()
                .eq(MetricRoleDO::getId, id)
                .one();
        
        if (entity == null) {
            throw new ServerException(-1, "角色不存在");
        }
        
        return toVO(entity);
    }

    @Override
    public Long create(MetricRoleDTO dto) {
        MetricRoleDO existingByType = this.lambdaQuery()
                .eq(MetricRoleDO::getRoleType, dto.getRoleType())
                .one();
        
        if (existingByType != null) {
            throw new ServerException(-1, "角色类型已存在: " + dto.getRoleType());
        }
        
        MetricRoleDO entity = new MetricRoleDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        
        this.save(entity);
        return entity.getId();
    }

    @Override
    public void update(MetricRoleDTO dto) {
        if (dto.getId() == null) {
            throw new ServerException(-1, "角色ID不能为空");
        }
        
        MetricRoleDO entity = this.lambdaQuery()
                .eq(MetricRoleDO::getId, dto.getId())
                .one();
        
        if (entity == null) {
            throw new ServerException(-1, "角色不存在");
        }
        
        if (!entity.getRoleType().equals(dto.getRoleType())) {
            MetricRoleDO existingByType = this.lambdaQuery()
                    .eq(MetricRoleDO::getRoleType, dto.getRoleType())
                    .ne(MetricRoleDO::getId, dto.getId())
                    .one();
            
            if (existingByType != null) {
                throw new ServerException(-1, "角色类型已存在: " + dto.getRoleType());
            }
        }
        
        BeanUtils.copyProperties(dto, entity);
        entity.setUpdateTime(LocalDateTime.now());
        
        this.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        MetricRoleDO entity = this.lambdaQuery()
                .eq(MetricRoleDO::getId, id)
                .one();
        
        if (entity == null) {
            throw new ServerException(-1, "角色不存在");
        }
        
        this.removeById(id);
    }

    private MetricRoleVO toVO(MetricRoleDO entity) {
        MetricRoleVO vo = new MetricRoleVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

}
