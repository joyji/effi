package com.rosino.cm.effi.layer.controller.admin;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.BoardProjectConfigDTO;
import com.rosino.cm.effi.layer.common.dto.BoardProjectDTO;
import com.rosino.cm.effi.layer.common.vo.BoardProjectConfigVO;
import com.rosino.cm.effi.layer.common.vo.ProjectVO;
import com.rosino.cm.effi.layer.service.CalendarBoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.rmi.ServerException;
import java.util.List;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;


/**
 * <p>
 * 日历看板表 前端控制器
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Tag(name = "【日历看板前端控制器】")
@Slf4j
@RestController
@RequestMapping("/calendarBoard")
public class CalendarBoardController {

    @Autowired
    private CalendarBoardService calendarBoardService;

    /**
     *   看板项目配置分页列表
     * @return
     */
    @Operation(summary = "看板项目配置分页列表。分页及修订里的列表,公用此接口。当查询的是分页时，page:1 limit:10,当查询的是列表时,可把limit(每页显示多少条)分页参数扩大，page:1 limit:5000 ")
    @PostMapping("/boardProjectConfigList")
    public CommonResult boardProjectConfigList(@RequestBody BoardProjectDTO boardProjectDTO) {
        PageResult<BoardProjectConfigVO>  boardProjectConfigList = calendarBoardService.boardProjectConfigList(boardProjectDTO);
        return success(boardProjectConfigList);
    }

    /**
     *   看板项目配置修订
     * @return
     */
    @Operation(summary = "看板项目配置修订")
    @PostMapping("/updateBoardProjectConfig")
    public CommonResult updateBoardProjectConfig(@RequestBody @Valid List<BoardProjectConfigDTO> boardProjectConfigDTO) throws ServerException {
        calendarBoardService.updateBoardProjectConfig(boardProjectConfigDTO);
        return success("修订成功");
    }

    /**
     *   看板项目配置修订时项目复选框接口
     * @return
     */
    @Operation(summary = "看板项目配置修订时项目复选框接口")
    @GetMapping("/configProjectList")
    public CommonResult configProjectList() {
        List<ProjectVO> projectVos= calendarBoardService.configProjectList();
        return success(projectVos);
    }
}
