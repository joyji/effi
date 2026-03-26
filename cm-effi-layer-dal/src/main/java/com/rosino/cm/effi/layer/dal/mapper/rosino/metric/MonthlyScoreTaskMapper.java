package com.rosino.cm.effi.layer.dal.mapper.rosino.metric;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.metric.MonthlyScoreTaskDO;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface MonthlyScoreTaskMapper extends BaseMapper<MonthlyScoreTaskDO> {

    default List<MonthlyScoreTaskDO> selectByScorerAndMonth(String scorerCode, String scoringMonth) {
        return selectList(new LambdaQueryWrapper<MonthlyScoreTaskDO>()
                .eq(MonthlyScoreTaskDO::getScorerCode, scorerCode)
                .eq(MonthlyScoreTaskDO::getScoringMonth, scoringMonth)
                .eq(MonthlyScoreTaskDO::getDeleted, 0)
                .orderByAsc(MonthlyScoreTaskDO::getScoringStatus)
                .orderByAsc(MonthlyScoreTaskDO::getAssesseeName));
    }

    default List<MonthlyScoreTaskDO> selectByMonth(String scoringMonth) {
        return selectList(new LambdaQueryWrapper<MonthlyScoreTaskDO>()
                .eq(MonthlyScoreTaskDO::getScoringMonth, scoringMonth)
                .eq(MonthlyScoreTaskDO::getDeleted, 0)
                .orderByAsc(MonthlyScoreTaskDO::getScoringStatus)
                .orderByAsc(MonthlyScoreTaskDO::getAssesseeName));
    }

    default MonthlyScoreTaskDO selectByMonthAndAssessee(String scoringMonth, String assesseeCode) {
        return selectOne(new LambdaQueryWrapper<MonthlyScoreTaskDO>()
                .eq(MonthlyScoreTaskDO::getScoringMonth, scoringMonth)
                .eq(MonthlyScoreTaskDO::getAssesseeCode, assesseeCode)
                .eq(MonthlyScoreTaskDO::getDeleted, 0)
                .last("LIMIT 1"));
    }
}
