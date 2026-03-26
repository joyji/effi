package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.biz.mit.framework.mybatis.core.mapper.BaseMapperX;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.UserAbsenceDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface UserAbsenceMapper extends BaseMapper<UserAbsenceDO> {
    List<UserAbsenceDO> selectWithUserIdAndDate(String userId, LocalDate attendanceDate);

    default List<UserAbsenceDO> selectAll(){
        return selectList(new LambdaQueryWrapper<UserAbsenceDO>());
    }

    default UserAbsenceDO selectByProcessId(String instanceId, String clientId){
        return selectOne(new LambdaQueryWrapper<UserAbsenceDO>()
                .eq(UserAbsenceDO::getFlowKey, instanceId)
                .eq(UserAbsenceDO::getClient, clientId));
    }

    @Select("delete from t_cmel_user_absence where client='DINGDING'")
    void deleteDINGDING();
}
