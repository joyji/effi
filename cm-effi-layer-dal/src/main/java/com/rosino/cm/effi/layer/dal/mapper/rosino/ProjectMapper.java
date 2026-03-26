package com.rosino.cm.effi.layer.dal.mapper.rosino;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.common.vo.ProjectLevelCountVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.ProjectDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 项目信息表 Mapper 接口
 * </p>
 *
 * @author 彭雪剑
 * @since 2025-08-05
 */
@Mapper
public interface ProjectMapper extends BaseMapper<ProjectDO> {

    List<ProjectLevelCountVO> queryProjectLevelCount(String deptName);

}
