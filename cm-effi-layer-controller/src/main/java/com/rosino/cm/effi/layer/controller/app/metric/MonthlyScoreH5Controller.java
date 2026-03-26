package com.rosino.cm.effi.layer.controller.app.metric;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyScoreSaveReqDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyAssesseeVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreDetailVO;
import com.rosino.cm.effi.layer.service.metric.MonthlyScoreTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * H5 端月度评分接口（评分责任人使用）
 */
@Tag(name = "【H5月度评分】")
@RestController
@RequestMapping("/layer/h5/monthly-score")
@PermitAll
public class MonthlyScoreH5Controller {

    @Autowired
    private MonthlyScoreTaskService monthlyScoreTaskService;

    @Operation(summary = "评分人查看待评列表")
    @GetMapping("/assessees")
    @PermitAll
    public CommonResult<List<MonthlyAssesseeVO>> getAssesseeList(
            @RequestParam String scorerCode,
            @RequestParam String month) {
        return success(monthlyScoreTaskService.getAssesseesForScorer(scorerCode, month));
    }

    @Operation(summary = "获取定性指标评分表单")
    @GetMapping("/scoring-form")
    @PermitAll
    public CommonResult<MonthlyScoreDetailVO> getScoringForm(@RequestParam Long taskId) {
        return success(monthlyScoreTaskService.getMonthlyScoreDetail(taskId));
    }

    @Operation(summary = "提交定性评分")
    @PostMapping("/submit-scores")
    @PermitAll
    public CommonResult<Boolean> submitScores(@RequestBody @Valid MonthlyScoreSaveReqDTO reqDTO) {
        monthlyScoreTaskService.saveQualitativeScores(reqDTO);
        return success(Boolean.TRUE);
    }

    @Operation(summary = "获取已推送的月份列表")
    @GetMapping("/pushed-months")
    @PermitAll
    public CommonResult<List<String>> getPushedMonths() {
        return success(monthlyScoreTaskService.getPushedMonthList());
    }
}
