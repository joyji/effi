package com.rosino.cm.effi.layer.dal.mapper.rosino.tests;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.tests.TestCaseDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TestCaseMapper extends BaseMapper<TestCaseDO> {
    default List<TestCaseDO> selectByUserAndDate(String userCode, LocalDateTime start, LocalDateTime end){
        return selectList(new LambdaQueryWrapper<TestCaseDO>()
                .eq(TestCaseDO::getCreatorId, userCode)
                .ge(TestCaseDO::getCreatedTime, start)
                .lt(TestCaseDO::getCreatedTime, end));
    }
}
