package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserMonthProjectDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-21
 * @Description: 用户月度项目数据 Mapper 接口
 */
@Mapper
public interface UserMonthProjectMapper extends BaseMapper<UserMonthProjectDO> {

    /**
     * 根据 oneId 和 month 查询记录
     */
    default UserMonthProjectDO selectByOneIdAndMonth(String oneId, String month) {
        return selectOne(new LambdaQueryWrapper<UserMonthProjectDO>()
                .eq(UserMonthProjectDO::getOneId, oneId)
                .eq(UserMonthProjectDO::getMonth, month));
    }

    /**
     * 根据 oneId 查询所有月度记录
     */
    default List<UserMonthProjectDO> selectByOneId(String oneId) {
        return selectList(new LambdaQueryWrapper<UserMonthProjectDO>()
                .eq(UserMonthProjectDO::getOneId, oneId));
    }
}
