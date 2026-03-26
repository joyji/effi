package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.common.dto.IssuePointTimeDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-10 16:27
 * @Description：
 */
@Mapper
public interface IssueMapper extends BaseMapper<IssuePointTimeDTO> {

    List<IssuePointTimeDTO> getIssuePointTimeById(Long id);
}
