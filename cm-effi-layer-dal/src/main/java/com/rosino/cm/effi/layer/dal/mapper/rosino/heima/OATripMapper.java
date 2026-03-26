package com.rosino.cm.effi.layer.dal.mapper.rosino.heima;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.OATripDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description: OA出差数据 Mapper 接口
 */
@Mapper
public interface OATripMapper extends BaseMapper<OATripDO> {

    /**
     * 统计指定oneId的不同流程实例数量
     * @param oneId 用户唯一标识
     * @return 不同流程实例的数量
     */
    @Select("SELECT COUNT(DISTINCT process_instance_no) FROM t_cmel_oa_trip WHERE one_id = #{oneId}")
    Integer selectDistinctProcessInstanceCount(@Param("oneId") String oneId);
}
