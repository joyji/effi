package com.rosino.cm.effi.layer.dal.mapper.rosino.staff;

import com.rosino.biz.mit.framework.mybatis.core.mapper.BaseMapperX;
import com.rosino.cm.effi.layer.dal.entity.rosino.staff.PostDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PostMapper extends BaseMapperX<PostDO> {

    @Select("DELETE FROM t_cmel_post")
    void deleteAllPost();
}
