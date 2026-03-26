package com.rosino.cm.effi.layer.dal.mapper.rosino.tests;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.tests.TestPlanCaseExecutionDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TestPlanCaseExecMapper extends BaseMapper<TestPlanCaseExecutionDO> {
    default List<TestPlanCaseExecutionDO> selectByUserAndDate(String userCode, LocalDateTime start, LocalDateTime end){
        return selectList(new LambdaQueryWrapper<TestPlanCaseExecutionDO>()
                .eq(TestPlanCaseExecutionDO::getExecutorId, userCode)
                .ge(TestPlanCaseExecutionDO::getExecutedTime, start)
                .lt(TestPlanCaseExecutionDO::getExecutedTime, end));
    }
}
