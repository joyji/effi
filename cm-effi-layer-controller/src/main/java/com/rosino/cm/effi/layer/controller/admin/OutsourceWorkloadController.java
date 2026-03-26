package com.rosino.cm.effi.layer.controller.admin;

import com.rosino.cm.effi.layer.common.vo.ApiResult;
import com.rosino.cm.effi.layer.common.vo.outsource.OutsourceWorkloadReqVO;
import com.rosino.cm.effi.layer.common.vo.outsource.OutsourceWorkloadRespVO;
import com.rosino.cm.effi.layer.service.outsource.OutsourceWorkloadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 外包人员工作量统计 Controller
 */
@Tag(name = "管理后台 - 外包人员工作量统计")
@RestController
@RequestMapping("/layer/outsource-workload")
@Validated
@RequiredArgsConstructor
public class OutsourceWorkloadController {

    private final OutsourceWorkloadService outsourceWorkloadService;

    @Operation(summary = "查询外包人员工作量统计")
    @PostMapping("/list")
    @PermitAll
    public ApiResult<List<OutsourceWorkloadRespVO>> list(@Validated @RequestBody OutsourceWorkloadReqVO reqVO) {
        List<OutsourceWorkloadRespVO> result = outsourceWorkloadService.getOutsourceWorkload(reqVO);
        return ApiResult.success(result);
    }
}
