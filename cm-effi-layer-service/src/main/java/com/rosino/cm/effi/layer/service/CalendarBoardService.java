package com.rosino.cm.effi.layer.service;


import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.BoardProjectConfigDTO;
import com.rosino.cm.effi.layer.common.dto.BoardProjectDTO;
import com.rosino.cm.effi.layer.common.vo.BoardProjectConfigVO;
import com.rosino.cm.effi.layer.common.vo.ProjectVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.CalendarBoardDO;

import java.rmi.ServerException;
import java.util.List;

/**
 * <p>
 * 日历看板表 服务类
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
public interface CalendarBoardService extends BaseService<CalendarBoardDO>{
    /**
     *   看板项目配置分页列表
     * @return
     */
    PageResult<BoardProjectConfigVO> boardProjectConfigList(BoardProjectDTO boardProjectDTO);


    /**
     *   看板项目配置修订
     * @return
     */
    void updateBoardProjectConfig(List<BoardProjectConfigDTO> boardProjectConfigDTO) throws ServerException;

    /**
     *   看板项目配置修订时项目复选框接口 id ,projectName
     * @return
     */
    List<ProjectVO> configProjectList();
}
