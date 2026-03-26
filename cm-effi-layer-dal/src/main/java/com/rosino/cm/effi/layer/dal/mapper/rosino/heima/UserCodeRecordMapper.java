package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserCodeRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: 用户代码提交记录 Mapper 接口
 */
@Mapper
public interface UserCodeRecordMapper extends BaseMapper<UserCodeRecordDO> {

    default List<UserCodeRecordDO> selectByOneId(String oneId) {
        return selectList(new LambdaQueryWrapper<UserCodeRecordDO>()
                .eq(UserCodeRecordDO::getOneId, oneId));
    }

    default void deleteByOneId(String oneId) {
        delete(new LambdaQueryWrapper<UserCodeRecordDO>()
                .eq(UserCodeRecordDO::getOneId, oneId));
    }
}
