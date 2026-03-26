package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.rosino.biz.mit.framework.mybatis.core.mapper.BaseMapperX;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.DepartDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DeptMapper extends BaseMapperX<DepartDO> {

    @Select("DELETE FROM  t_cmel_dept")
    void deleteAllDept();
}
