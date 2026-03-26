package com.rosino.cm.effi.layer.dal.mapper.fangyun;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.fangyun.FySubjectiveScoreDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;

@Mapper
@DS("fangyun")
public interface FySubjectiveScoreMapper extends BaseMapper<FySubjectiveScoreDO> {

    default FySubjectiveScoreDO selectByOneIdAndDate(String oneId, LocalDate evaluationDate) {
        return selectOne(new LambdaQueryWrapper<FySubjectiveScoreDO>()
                .eq(FySubjectiveScoreDO::getOneId, oneId)
                .eq(FySubjectiveScoreDO::getEvaluationDate, evaluationDate));
    }
}
