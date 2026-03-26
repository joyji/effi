package com.rosino.cm.effi.layer.service.report.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.framework.security.core.service.SecurityFrameworkService;
import com.rosino.cm.effi.layer.common.vo.report.ReportModuleRespVO;
import com.rosino.cm.effi.layer.common.vo.report.ReportModuleSaveReqVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.report.ReportModuleDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.report.ReportModuleMapper;
import com.rosino.cm.effi.layer.service.report.ReportModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报表模块配置 Service 实现类
 *
 * @author qoder
 * @since 2026-03-26
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ReportModuleServiceImpl implements ReportModuleService {

    private final ReportModuleMapper reportModuleMapper;
    private final SecurityFrameworkService securityFrameworkService;

    @Override
    public Long createReportModule(ReportModuleSaveReqVO reqVO) {
        ReportModuleDO entity = new ReportModuleDO();
        entity.setName(reqVO.getName());
        entity.setCode(reqVO.getCode());
        entity.setIcon(reqVO.getIcon());
        entity.setDescription(reqVO.getDescription());
        entity.setRoutePath(reqVO.getRoutePath());
        entity.setRoleCodes(reqVO.getRoleCodes());
        entity.setSort(reqVO.getSort() != null ? reqVO.getSort() : 0);
        entity.setStatus(reqVO.getStatus() != null ? reqVO.getStatus() : 0);
        reportModuleMapper.insert(entity);
        log.info("创建报表模块: name={}, code={}", reqVO.getName(), reqVO.getCode());
        return entity.getId();
    }

    @Override
    public void updateReportModule(ReportModuleSaveReqVO reqVO) {
        ReportModuleDO entity = reportModuleMapper.selectById(reqVO.getId());
        if (entity == null) {
            throw new RuntimeException("报表模块不存在");
        }
        entity.setName(reqVO.getName());
        entity.setCode(reqVO.getCode());
        entity.setIcon(reqVO.getIcon());
        entity.setDescription(reqVO.getDescription());
        entity.setRoutePath(reqVO.getRoutePath());
        entity.setRoleCodes(reqVO.getRoleCodes());
        entity.setSort(reqVO.getSort());
        entity.setStatus(reqVO.getStatus());
        reportModuleMapper.updateById(entity);
        log.info("更新报表模块: id={}, name={}", reqVO.getId(), reqVO.getName());
    }

    @Override
    public void deleteReportModule(Long id) {
        ReportModuleDO entity = reportModuleMapper.selectById(id);
        if (entity == null) {
            throw new RuntimeException("报表模块不存在");
        }
        reportModuleMapper.deleteById(id);
        log.info("删除报表模块: id={}, name={}", id, entity.getName());
    }

    @Override
    public List<ReportModuleRespVO> getReportModuleList() {
        List<ReportModuleDO> list = reportModuleMapper.selectList(
                new LambdaQueryWrapper<ReportModuleDO>().orderByAsc(ReportModuleDO::getSort));
        return list.stream().map(this::convertToRespVO).collect(Collectors.toList());
    }

    @Override
    public List<ReportModuleRespVO> getVisibleReportModuleList() {
        // 1. 查询所有启用的报表模块
        List<ReportModuleDO> list = reportModuleMapper.selectList(
                new LambdaQueryWrapper<ReportModuleDO>()
                        .eq(ReportModuleDO::getStatus, 0)
                        .orderByAsc(ReportModuleDO::getSort));

        // 2. 按角色过滤
        return list.stream()
                .filter(module -> {
                    // roleCodes 为空表示所有人可见
                    if (StrUtil.isBlank(module.getRoleCodes())) {
                        return true;
                    }
                    // 检查当前用户是否拥有任一角色
                    String[] roles = module.getRoleCodes().split(",");
                    return securityFrameworkService.hasAnyRoles(roles);
                })
                .map(this::convertToRespVO)
                .sorted(Comparator.comparingInt(vo -> vo.getSort() != null ? vo.getSort() : 0))
                .collect(Collectors.toList());
    }

    private ReportModuleRespVO convertToRespVO(ReportModuleDO entity) {
        ReportModuleRespVO vo = new ReportModuleRespVO();
        vo.setId(entity.getId());
        vo.setName(entity.getName());
        vo.setCode(entity.getCode());
        vo.setIcon(entity.getIcon());
        vo.setDescription(entity.getDescription());
        vo.setRoutePath(entity.getRoutePath());
        vo.setRoleCodes(entity.getRoleCodes());
        vo.setSort(entity.getSort());
        vo.setStatus(entity.getStatus());
        vo.setCreateTime(entity.getCreateTime());
        vo.setUpdateTime(entity.getUpdateTime());
        return vo;
    }

}
