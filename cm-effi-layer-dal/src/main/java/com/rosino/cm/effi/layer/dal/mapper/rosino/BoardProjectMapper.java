package com.rosino.cm.effi.layer.dal.mapper.rosino;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.BoardProjectDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 日历看板与项目关联表 Mapper 接口
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Mapper
public interface BoardProjectMapper extends BaseMapper<BoardProjectDO> {

}
