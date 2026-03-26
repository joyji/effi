package com.rosino.cm.effi.layer.dal.mapper.rosino.itsm;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmBugDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * ITSM缺陷表 Mapper 接口
 * </p>
 *
 * @author ex-caotan
 * @since 2025-08-05
 */
@Mapper
public interface ItsmBugMapper extends BaseMapper<ItsmBugDO> {
    // 可在此添加自定义查询方法

    int realDeleteByIds(List<Long> ids);
}
