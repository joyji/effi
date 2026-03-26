package com.rosino.cm.effi.layer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.rosino.biz.mit.framework.web.core.util.WebFrameworkUtils;
import com.rosino.cm.effi.layer.common.dto.ProjectDTO;
import com.rosino.cm.effi.layer.common.enums.ProjectLevelEnum;
import com.rosino.cm.effi.layer.common.enums.ProjectStatusEnum;
import com.rosino.cm.effi.layer.common.enums.ProjectTypeEnum;
import com.rosino.cm.effi.layer.common.vo.ProjectLevelCountVO;
import com.rosino.cm.effi.layer.common.vo.ProjectVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.ProjectDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.issue.EpicRequirementMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.ProjectMapper;
import com.rosino.cm.effi.layer.dal.mapper.rosino.staff.UserMapper;
import com.rosino.cm.effi.layer.service.ProjectService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 项目信息表 服务实现类
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Service
@Slf4j
public class ProjectServiceImpl extends BaseServiceImpl<ProjectMapper, ProjectDO> implements ProjectService {

    @Autowired
    private ProjectMapper projectMapper;
    @Autowired
    private EpicRequirementMapper epicRequirementMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 效能数字化项目分级分布查询接口
     *
     * @return
     */
    @Override
    public List<ProjectLevelCountVO> queryProjectLevelCount() {
        String oneID = WebFrameworkUtils.getLoginUserUniqueId();
        UserDO userDO = userMapper.selectByOneId(Long.valueOf(oneID));
        String departmentName = "/";
        if(Objects.nonNull(userDO) ){
            departmentName = Objects.equals(userDO.getDepartmentName(), "信息部") ? null : userDO.getDepartmentName();
        }

        // 查询符合条件数据
        List<ProjectLevelCountVO> projectCountList= projectMapper.queryProjectLevelCount(departmentName);
        Map<String, Integer> projectCountMap = Optional.ofNullable(projectCountList).orElse(new ArrayList<>()).stream().filter(vo -> Objects.nonNull(vo.getProjectLevel()))
                .collect(Collectors.toMap(ProjectLevelCountVO::getProjectLevel, ProjectLevelCountVO::getProjectCount, (existing, replacement) -> existing));

        List<ProjectLevelCountVO> requirementCountList= epicRequirementMapper.queryProjectLevelCount(departmentName);
        Map<String, Integer> requirementCountMap= Optional.ofNullable(requirementCountList).orElse(new ArrayList<>()).stream().filter(vo -> Objects.nonNull(vo.getProjectLevel()))
                .collect(Collectors.toMap(ProjectLevelCountVO::getProjectLevel, ProjectLevelCountVO::getRequirementCount, (existing, replacement) -> existing));

        // 补全缺失的项目等级，初始化为0
        List<ProjectLevelCountVO> result = new ArrayList<>();
        for (String projectLevel : ProjectLevelEnum.getAllProjectLevel()) {
            result.add(new ProjectLevelCountVO(projectLevel, projectCountMap.get(projectLevel), requirementCountMap.get(projectLevel)));
        }
        return result;
    }

    /**
     * 系统/项目清单查询接口
     *
     * @return
     */
    @Override
    public List<ProjectVO> querySystemProjectList(ProjectDTO projectDTO) {
        String oneID = WebFrameworkUtils.getLoginUserUniqueId();
        UserDO userDO = userMapper.selectByOneId(Long.valueOf(oneID));
        String departmentName = "/";
        if(Objects.nonNull(userDO) ){
            departmentName = Objects.equals(userDO.getDepartmentName(), "信息部") ? null : userDO.getDepartmentName();
        }

        //查询符合条件的数据
        LambdaQueryWrapper<ProjectDO> queryWrapper = new LambdaQueryWrapper<ProjectDO>().eq(ProjectDO::getDeleted, 0).eq(ProjectDO::getProjectLevel, projectDTO.getProjectLevel()).isNotNull(ProjectDO::getProjectLevel)
                .eq(ProjectDO::getProjectStatus, ProjectStatusEnum.START.getName()).ne(ProjectDO::getProjectType, ProjectTypeEnum.BOARD_PROJECT.getName()).orderByAsc(ProjectDO::getProjectName).select(ProjectDO::getId, ProjectDO::getProjectName,ProjectDO::getProjectLevel, ProjectDO::getOwner);

        // 如果departmentName不为null，则添加模糊匹配relatedDepartment字段的条件
        if (departmentName != null) {
            queryWrapper.like(ProjectDO::getRelatedDepartment, departmentName);
        }

        List<ProjectDO> projects = projectMapper.selectList(queryWrapper);
        // 初始化结果Map
        List<ProjectVO> projectVos = new ArrayList<>();
        CollectionUtils.emptyIfNull(projects).forEach(project -> {
            ProjectVO resProjectDTO = new ProjectVO();
            BeanUtils.copyProperties(project, resProjectDTO);
            projectVos.add(resProjectDTO);
        });
        return projectVos;
    }

    /**
     *   看板项目配置修订时项目复选框接口
     * @return
     */
    @Override
    public List<ProjectVO> configProjectList() {
        // 按照条件查询项目 选择Devops平台录入的敏捷项目和标准项目
        List<ProjectDO> projects  = this.lambdaQuery().eq(ProjectDO::getDeleted, 0).eq(ProjectDO::getProjectStatus, ProjectStatusEnum.START.getName())
                .ne(ProjectDO::getProjectType, ProjectTypeEnum.BOARD_PROJECT.getName()).isNotNull(ProjectDO::getProjectLevel).orderByAsc(ProjectDO::getProjectName).list();
        // 将Project列表转换为ResProjectVo列表
        List<ProjectVO> resProjectVos = CollectionUtils.emptyIfNull(projects).stream().map(project -> {
            ProjectVO vo = new ProjectVO();
            vo.setId(project.getId());
            vo.setProjectName(project.getProjectName());
            return vo;
        }).collect(Collectors.toList());
        return resProjectVos;
    }

}
