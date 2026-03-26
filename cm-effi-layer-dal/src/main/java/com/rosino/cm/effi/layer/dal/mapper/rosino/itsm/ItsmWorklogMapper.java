package com.rosino.cm.effi.layer.dal.mapper.rosino.itsm;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rosino.cm.effi.layer.dal.entity.rosino.itsm.ItsmWorklogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * ITSM工作日志表 Mapper 接口
 * </p>
 *
 * @author ex-caotan
 * @since 2025-08-08
 */
@Mapper
public interface ItsmWorklogMapper extends BaseMapper<ItsmWorklogDO> {
    // 可在此添加自定义查询方法
    int realDeleteByIds(List<Long> ids);
}
