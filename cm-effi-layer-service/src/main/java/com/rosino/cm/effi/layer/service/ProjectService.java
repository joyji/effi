package com.rosino.cm.effi.layer.service;

import com.rosino.cm.effi.layer.common.dto.ProjectDTO;
import com.rosino.cm.effi.layer.common.vo.ProjectLevelCountVO;
import com.rosino.cm.effi.layer.common.vo.ProjectVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.ProjectDO;

import java.util.List;

/**
 * <p>
 * 项目信息表 服务类
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
public interface ProjectService  extends BaseService<ProjectDO>{

    /**
     * 效能数字化项目分级分布查询接口
     * @return
     */
    List<ProjectLevelCountVO> queryProjectLevelCount();

    /**
     * 系统/项目清单查询接口
     * @return
     */
    List<ProjectVO> querySystemProjectList(ProjectDTO projectDTO);

    /**
     *   看板项目配置修订时项目复选框接口 id ,projectName
     * @return
     */
    List<ProjectVO> configProjectList();
}
