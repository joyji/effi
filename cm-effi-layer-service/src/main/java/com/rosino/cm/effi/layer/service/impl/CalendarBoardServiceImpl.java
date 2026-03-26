package com.rosino.cm.effi.layer.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.rosino.biz.mit.framework.common.exception.ServerException;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.BoardProjectConfigDTO;
import com.rosino.cm.effi.layer.common.dto.BoardProjectDTO;
import com.rosino.cm.effi.layer.common.vo.BoardProjectConfigVO;
import com.rosino.cm.effi.layer.common.vo.ProjectVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.BoardProjectDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.CalendarBoardDO;
import com.rosino.cm.effi.layer.dal.entity.rosino.ProjectDO;
import com.rosino.cm.effi.layer.dal.mapper.rosino.CalendarBoardMapper;
import com.rosino.cm.effi.layer.service.BoardProjectService;
import com.rosino.cm.effi.layer.service.CalendarBoardService;
import com.rosino.cm.effi.layer.service.ProjectService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.rosino.biz.mit.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.rosino.cm.effi.layer.common.constants.ErrorCodeConstants.*;


/**
 * <p>
 * 日历看板表 服务实现类
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Service
public class CalendarBoardServiceImpl extends BaseServiceImpl<CalendarBoardMapper, CalendarBoardDO> implements CalendarBoardService {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private CalendarBoardMapper calendarBoardMapper;

    @Autowired
    private BoardProjectService boardProjectService;

    /**
     *   看板项目配置分页列表
     * @return
     */
    @Override
    public PageResult<BoardProjectConfigVO> boardProjectConfigList(BoardProjectDTO boardProjectDTO) {
        Page<BoardProjectConfigDTO> page = new Page<>(boardProjectDTO.getPageNo(), boardProjectDTO.getPageSize());
        // 当pageSize为0时，查询全部数据
        if (boardProjectDTO.getPageSize() == 0) {
            page.setSize(Integer.MAX_VALUE);
        }
        IPage<BoardProjectConfigVO> boardProjectConfigDOIPage = calendarBoardMapper.boardProjectConfigList(page, boardProjectDTO);
        //按看板名称分组
        boardProjectConfigDOIPage.getRecords().stream().forEach(record -> {
            if (record.getProjectIds() != null) {
                List<String> projectIdList = Arrays.asList(record.getProjectIds().split(";"));
                record.setProjectIdList(projectIdList); // 假设BoardProjectConfigDTO中有projectIdList字段
            }
            if (record.getProjectNames() != null) {
                List<String> projectNameList = Arrays.asList(record.getProjectNames().split(";"));
                record.setProjectNameList(projectNameList); // 假设BoardProjectConfigDTO中有projectNameList字段
            }
        });
        return new PageResult<>(boardProjectConfigDOIPage.getRecords(), boardProjectConfigDOIPage.getTotal());
    }

    /**
     *   看板项目配置修订
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateBoardProjectConfig(List<BoardProjectConfigDTO> boardProjectConfigDTOList) throws ServerException {
        //  基础参数校验
        if (ObjectUtils.isEmpty(boardProjectConfigDTOList)) {
            throw new ServerException(-1,"配置信息不能为空");
        }

        Set<String> uniqueBoardNames = new HashSet<>();
        Set<Integer> uniqueDisplayOrders = new HashSet<>();
        for (BoardProjectConfigDTO configDTO : boardProjectConfigDTOList) {
            if(!StringUtils.equals(configDTO.getRevisionStatus(),"delete" )){
                // 校验boardName是否重复
                if (!uniqueBoardNames.add(configDTO.getBoardName())) {
                    throw exception(BOARD_NAME_EXISTS,configDTO.getBoardName());
                }
                // 校验displayOrder是否重复
                if (!uniqueDisplayOrders.add(configDTO.getDisplayOrder())) {
                    throw exception(DISPLAY_ORDER_EXISTS,configDTO.getDisplayOrder());
                }
            }
        }

        for (BoardProjectConfigDTO boardProjectConfigDTO : boardProjectConfigDTOList) {
            if (boardProjectConfigDTO.getId()==null) {
                // 新增操作
                CalendarBoardDO config = new CalendarBoardDO();
                BeanUtils.copyProperties(boardProjectConfigDTO, config);
                config.setRevisionDate(LocalDateTime.now());
                config.setCreator("system");
                config.setCreateTime(LocalDateTime.now());
                //新增看板信息
                calendarBoardMapper.insert(config);
                //新增看板与项目关联信息 一对多
                boardProjectSaveBatch(boardProjectConfigDTO, config);
            } else {
                //判断是删除还是编辑
                if (StringUtils.equals(boardProjectConfigDTO.getRevisionStatus(),"delete")){
                    //删除日历看板表数据
                    calendarBoardMapper.deleteById(boardProjectConfigDTO.getId());
                    //删除看板与项目表关联数据 一对多
                    List<BoardProjectDO> removeBoardProjectList = boardProjectService.lambdaQuery().eq(BoardProjectDO::getBoardId, boardProjectConfigDTO.getId()).list();
                    //先删除，在新增
                    boardProjectService.removeBatchByIds(removeBoardProjectList);
                }else if (StringUtils.equals(boardProjectConfigDTO.getRevisionStatus(),"update")){
                    // 更新操作
                    CalendarBoardDO calendarBoard = calendarBoardMapper.selectById(boardProjectConfigDTO.getId());
                    BeanUtils.copyProperties(boardProjectConfigDTO, calendarBoard);
                    calendarBoard.setRevisionDate(LocalDateTime.now());
                    calendarBoard.setCreator("system");
                    calendarBoard.setCreateTime(LocalDateTime.now());
                    //更新看板信息
                    calendarBoardMapper.updateById(calendarBoard);
                    //更新看板与项目关联信息 一对多
                    List<BoardProjectDO> removeBoardProjectList = boardProjectService.lambdaQuery().eq(BoardProjectDO::getBoardId, boardProjectConfigDTO.getId()).list();
                    //先删除，在新增
                    boardProjectService.removeBatchByIds(removeBoardProjectList);
                    boardProjectSaveBatch(boardProjectConfigDTO, calendarBoard);
                }
            }

        }
    }

    /**
     *   看板项目配置修订时项目复选框接口
     * @return
     */
    @Override
    public List<ProjectVO> configProjectList() {
        // TODO 按照条件查询项目 选择Devops平台录入的敏捷项目和标准项目
        List<ProjectDO> projects  = projectService.lambdaQuery().eq(ProjectDO::getDeleted,0).list();
        // 将Project列表转换为ResProjectVo列表
        List<ProjectVO> resProjectVos = CollectionUtils.emptyIfNull(projects).stream().map(project -> {
            ProjectVO vo = new ProjectVO();
            vo.setId(project.getId());
            vo.setProjectName(project.getProjectName());
            return vo;
        }).collect(Collectors.toList());
        return resProjectVos;
    }
    /*==========================================================================公共方法区域=========================================================*/

    /**
     * 批量新增看板与项目对应关系表数据
     * @param boardProjectConfigDTO
     * @param calendarBoard
     */
    private void boardProjectSaveBatch(BoardProjectConfigDTO boardProjectConfigDTO, CalendarBoardDO calendarBoard) {
        List<BoardProjectDO> boardProjectList=new ArrayList<>();
        boardProjectConfigDTO.getProjectIdList().forEach(projectId->{
            BoardProjectDO boardProject=new BoardProjectDO();
            boardProject.setBoardId(calendarBoard.getId());
            boardProject.setProjectId(projectId);
            boardProject.setCreator("system");
            boardProject.setCreateTime(LocalDateTime.now());
            boardProjectList.add(boardProject);
        });
        boardProjectService.saveBatch(boardProjectList);
    }

}
