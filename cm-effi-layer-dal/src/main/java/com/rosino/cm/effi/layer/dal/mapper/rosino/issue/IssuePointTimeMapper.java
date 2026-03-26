package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.IssuePointTimeDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

@Mapper
public interface IssuePointTimeMapper extends BaseMapper<IssuePointTimeDO> {
    default IssuePointTimeDO selectByStatus(Long id, String status){
        return selectOne(new LambdaQueryWrapper<IssuePointTimeDO>()
                .eq(IssuePointTimeDO::getTargetId, id)
                .eq(IssuePointTimeDO::getStatus, status));
    }

    /**
     * 统计指定用户在时间范围内验证(已验收)的缺陷数
     * @param userCode 用户工号(updater字段)
     * @param start 开始时间
     * @param end 结束时间
     * @return 验证的缺陷数量
     */
    default Long countVerifiedByUpdaterAndDate(String userCode, LocalDateTime start, LocalDateTime end) {
        return selectCount(new LambdaQueryWrapper<IssuePointTimeDO>()
                .eq(IssuePointTimeDO::getStatus, "已验收")
                .eq(IssuePointTimeDO::getUpdater, userCode)
                .ge(IssuePointTimeDO::getPointTime, start)
                .lt(IssuePointTimeDO::getPointTime, end));
    }
}
