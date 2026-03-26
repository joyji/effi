package com.rosino.cm.effi.layer.service.metric.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rosino.biz.mit.framework.common.exception.ServerException;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricDefDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MetricDefPageDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricDefVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MetricDefDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.metric.MetricDefMapper;
import com.rosino.cm.effi.layer.service.impl.BaseServiceImpl;
import com.rosino.cm.effi.layer.service.metric.MetricDefService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 指标定义 Service 实现
 *
 * @author jiying
 * @since 2026-03-19
 */
@Service
public class MetricDefServiceImpl extends BaseServiceImpl<MetricDefMapper, MetricDefDO> implements MetricDefService {

    @Override
    public PageResult<MetricDefVO> page(MetricDefPageDTO pageDTO) {
        Page<MetricDefDO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
        
        LambdaQueryWrapper<MetricDefDO> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(pageDTO.getCode())) {
            wrapper.like(MetricDefDO::getCode, pageDTO.getCode());
        }
        if (StringUtils.hasText(pageDTO.getName())) {
            wrapper.like(MetricDefDO::getName, pageDTO.getName());
        }
        if (StringUtils.hasText(pageDTO.getMetricType())) {
            wrapper.eq(MetricDefDO::getMetricType, pageDTO.getMetricType());
        }
        if (StringUtils.hasText(pageDTO.getStatus())) {
            wrapper.eq(MetricDefDO::getStatus, pageDTO.getStatus());
        }
        
        wrapper.orderByDesc(MetricDefDO::getCreateTime);
        
        IPage<MetricDefDO> result = this.page(page, wrapper);
        
        List<MetricDefVO> voList = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal());
    }

    @Override
    public List<MetricDefVO> listAll() {
        LambdaQueryWrapper<MetricDefDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MetricDefDO::getStatus, "ENABLED");
        wrapper.orderByAsc(MetricDefDO::getCode);
        
        List<MetricDefDO> list = this.list(wrapper);
        return list.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public MetricDefVO getById(Long id) {
        MetricDefDO entity = this.lambdaQuery()
                .eq(MetricDefDO::getId, id)
                .one();
        
        if (entity == null) {
            throw new ServerException(-1, "指标定义不存在");
        }
        
        return toVO(entity);
    }

    @Override
    public Long create(MetricDefDTO dto) {
        MetricDefDO existingByCode = this.lambdaQuery()
                .eq(MetricDefDO::getCode, dto.getCode())
                .one();
        
        if (existingByCode != null) {
            throw new ServerException(-1, "指标编码已存在: " + dto.getCode());
        }
        
        MetricDefDO entity = new MetricDefDO();
        BeanUtils.copyProperties(dto, entity);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        
        this.save(entity);
        return entity.getId();
    }

    @Override
    public void update(MetricDefDTO dto) {
        if (dto.getId() == null) {
            throw new ServerException(-1, "指标ID不能为空");
        }
        
        MetricDefDO entity = this.lambdaQuery()
                .eq(MetricDefDO::getId, dto.getId())
                .one();
        
        if (entity == null) {
            throw new ServerException(-1, "指标定义不存在");
        }
        
        if (!entity.getCode().equals(dto.getCode())) {
            MetricDefDO existingByCode = this.lambdaQuery()
                    .eq(MetricDefDO::getCode, dto.getCode())
                    .ne(MetricDefDO::getId, dto.getId())
                    .one();
            
            if (existingByCode != null) {
                throw new ServerException(-1, "指标编码已存在: " + dto.getCode());
            }
        }
        
        BeanUtils.copyProperties(dto, entity);
        entity.setUpdateTime(LocalDateTime.now());
        
        this.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        MetricDefDO entity = this.lambdaQuery()
                .eq(MetricDefDO::getId, id)
                .one();
        
        if (entity == null) {
            throw new ServerException(-1, "指标定义不存在");
        }
        
        this.removeById(id);
    }

    private MetricDefVO toVO(MetricDefDO entity) {
        MetricDefVO vo = new MetricDefVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

}
