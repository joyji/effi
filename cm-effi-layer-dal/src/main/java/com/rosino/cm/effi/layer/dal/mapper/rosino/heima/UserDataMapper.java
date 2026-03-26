package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.UserDataDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collections;
import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: 用户数据 Mapper 接口
 */
@Mapper
public interface UserDataMapper extends BaseMapper<UserDataDO> {

    default UserDataDO selectByOneId(String oneId) {
        return selectOne(new LambdaQueryWrapper<UserDataDO>()
                .eq(UserDataDO::getOneId, oneId));
    }
    
    /**
     * 批量根据 oneId 查询用户数据
     */
    default List<UserDataDO> selectByOneIds(List<String> oneIds) {
        if (oneIds == null || oneIds.isEmpty()) {
            return Collections.emptyList();
        }
        return selectList(new LambdaQueryWrapper<UserDataDO>()
                .in(UserDataDO::getOneId, oneIds));
    }
}
