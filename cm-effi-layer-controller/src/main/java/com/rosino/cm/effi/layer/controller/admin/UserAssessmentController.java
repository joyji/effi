package com.rosino.cm.effi.layer.controller.admin;

import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.vo.ApiResult;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentPageRespVO;
import com.rosino.cm.effi.layer.common.vo.user.UserAssessmentUpdateReqVO;
import com.rosino.cm.effi.layer.common.vo.user.UserSimpleRespVO;
import com.rosino.cm.effi.layer.common.vo.user.DeptSimpleRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.EnumDictDO;
import com.rosino.cm.effi.layer.service.user.UserAssessmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 人员考核 Controller
 *
 * @author qoder
 * @since 2026-03-17
 */
@Tag(name = "管理后台 - 人员考核")
@RestController
@RequestMapping("/layer/user-assessment")
@Validated
@RequiredArgsConstructor
public class UserAssessmentController {

    private final UserAssessmentService userAssessmentService;

    @Operation(summary = "获取人员考核分页列表")
    @PostMapping("/page")
    @PermitAll
    public ApiResult<PageResult<UserAssessmentPageRespVO>> page(@RequestBody UserAssessmentPageReqVO reqVO) {
        PageResult<UserAssessmentPageRespVO> result = userAssessmentService.getAssessmentPage(reqVO);
        return ApiResult.success(result);
    }

    @Operation(summary = "更新人员考核信息")
    @PostMapping("/update")
    @PermitAll
    public ApiResult<Boolean> update(@Validated @RequestBody UserAssessmentUpdateReqVO reqVO) {
        userAssessmentService.updateAssessment(reqVO);
        return ApiResult.success(true);
    }

    @Operation(summary = "获取信息部下所有正式员工列表")
    @GetMapping("/formal-employees")
    @PermitAll
    public ApiResult<List<UserSimpleRespVO>> getFormalEmployees() {
        List<UserSimpleRespVO> list = userAssessmentService.getFormalEmployeeList();
        return ApiResult.success(list);
    }

    @Operation(summary = "获取信息部下所有科室列表")
    @GetMapping("/depts")
    @PermitAll
    public ApiResult<List<DeptSimpleRespVO>> getDepts() {
        List<DeptSimpleRespVO> list = userAssessmentService.getDeptList();
        return ApiResult.success(list);
    }

    @Operation(summary = "获取职责字典列表")
    @GetMapping("/job-functions")
    @PermitAll
    public ApiResult<List<EnumDictDO>> getJobFunctions() {
        return ApiResult.success(userAssessmentService.getJobFunctionDictList());
    }
}
