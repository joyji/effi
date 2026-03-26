package com.rosino.cm.effi.layer.dal.mapper.rosino.issue;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.issue.BugDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Mapper
public interface BugMapper extends BaseMapper<BugDO> {
    default List<BugDO> selectByCreatorAndDate(String userCode, LocalDateTime start, LocalDateTime end) {
        return selectList(new LambdaQueryWrapper<BugDO>()
                .eq(BugDO::getCreator, userCode)
                .ge(BugDO::getCreateTime, start)
                .lt(BugDO::getCreateTime, end)
                .ne(BugDO::getType, "生产缺陷"));
    }

    default List<BugDO> selectCoAuthAndDate(String userCode, LocalDateTime start, LocalDateTime end) {
        return selectList(new LambdaQueryWrapper<BugDO>()
                .like(BugDO::getCoAuthorId, userCode)
                .ge(BugDO::getCreateTime, start)
                .lt(BugDO::getCreateTime, end)
                .notIn(BugDO::getSolution, Arrays.asList("无效bug", "重复bug","不予解决"))
                .ne(BugDO::getType, "生产缺陷")
        );
    }

    default List<BugDO> selectProdBugByDate(String userCode, LocalDateTime start, LocalDateTime end){
        return selectList(new LambdaQueryWrapper<BugDO>()
                .like(BugDO::getCoAuthorId, userCode)
                .ge(BugDO::getCreateTime, start)
                .lt(BugDO::getCreateTime, end)
                .eq(BugDO::getType, "生产缺陷")
        );
    }
}
