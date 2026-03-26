package com.rosino.cm.effi.layer.dal.mapper.rosino;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rosino.cm.effi.layer.common.dto.BoardProjectConfigDTO;
import com.rosino.cm.effi.layer.common.dto.BoardProjectDTO;
import com.rosino.cm.effi.layer.common.dto.DashboardCountDTO;
import com.rosino.cm.effi.layer.common.vo.BoardProjectConfigVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.CalendarBoardDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 日历看板表 Mapper 接口
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Mapper
public interface CalendarBoardMapper extends BaseMapper<CalendarBoardDO> {
    IPage<BoardProjectConfigVO> boardProjectConfigList(IPage<BoardProjectConfigDTO> page, @Param("boardProjectDTO") BoardProjectDTO boardProjectDTO);

    List<DashboardCountDTO> selectDashBoardCountList();

    DashboardCountDTO selectDashBoardById(Long boardId);
}
