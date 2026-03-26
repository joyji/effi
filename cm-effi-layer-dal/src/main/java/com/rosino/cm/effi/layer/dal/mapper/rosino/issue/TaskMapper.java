package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.TaskDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TaskMapper extends BaseMapper<TaskDO> {

    default List<TaskDO> selectByUserIdAndBetweenDate(String userCode, LocalDateTime start, LocalDateTime end){
        return selectList(new LambdaQueryWrapper<TaskDO>()
                .eq(TaskDO::getAssigneeId, userCode)
                .ge(TaskDO::getPlanEndTime, start)
                .lt(TaskDO::getPlanEndTime, end));
    }
}
