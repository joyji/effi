package com.rosino.cm.effi.layer.controller.admin.metric;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyQuantSyncReqDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyTaskInitiateReqDTO;
import com.rosino.cm.effi.layer.common.vo.metric.FangyunQuantSyncResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricQuantSyncResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricTaskPushResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreDetailVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreTaskVO;
import com.rosino.cm.effi.layer.common.vo.metric.QualitativeSyncResultVO;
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
 * 月度评分任务管理（PC端）
 */
@Tag(name = "【月度评分任务管理】")
@RestController
@RequestMapping("/layer/monthly-score-task")
@PermitAll
public class MonthlyScoreTaskController {

    @Autowired
    private MonthlyScoreTaskService monthlyScoreTaskService;

    @Operation(summary = "发起月度评分任务（批量创建 + 企微推送）")
    @PostMapping("/initiate")
    @PermitAll
    public CommonResult<MetricTaskPushResultVO> initiate(@RequestBody @Valid MonthlyTaskInitiateReqDTO reqDTO) {
        // Phase 1: 事务性创建任务（提交到DB，无论推送结果如何任务都已持久化）
        MetricTaskPushResultVO result = monthlyScoreTaskService.createMonthlyTasks(reqDTO);

        // Phase 2: 非事务性企微推送（最佳努力，失败不影响已创建任务）
        monthlyScoreTaskService.pushMonthlyTaskNotifications(reqDTO.getScoringMonth(), result);

        return success(result);
    }

    @Operation(summary = "重新推送企微通知（仅对 PENDING 状态的任务补发推送）")
    @PostMapping("/push-notify")
    @PermitAll
    public CommonResult<MetricTaskPushResultVO> pushNotify(@RequestParam String scoringMonth) {
        MetricTaskPushResultVO result = new MetricTaskPushResultVO();
        monthlyScoreTaskService.pushMonthlyTaskNotifications(scoringMonth, result);
        return success(result);
    }

    @Operation(summary = "查询月度评分任务列表")
    @GetMapping("/list")
    @PermitAll
    public CommonResult<List<MonthlyScoreTaskVO>> list(@RequestParam String scoringMonth) {
        return success(monthlyScoreTaskService.getMonthlyTaskList(scoringMonth));
    }

    @Operation(summary = "查看被考核人评分详情（按分类分组）")
    @GetMapping("/detail")
    @PermitAll
    public CommonResult<MonthlyScoreDetailVO> detail(@RequestParam Long taskId) {
        return success(monthlyScoreTaskService.getMonthlyScoreDetail(taskId));
    }

    @Operation(summary = "同步月度定量分数（从外部数据库回填）")
    @PostMapping("/sync-quant")
    @PermitAll
    public CommonResult<MetricQuantSyncResultVO> syncQuant(@RequestBody @Valid MonthlyQuantSyncReqDTO reqDTO) {
        return success(monthlyScoreTaskService.syncMonthlyQuantScores(reqDTO));
    }

    @Operation(summary = "同步定性分数到方云")
    @PostMapping("/sync-qualitative")
    @PermitAll
    public CommonResult<QualitativeSyncResultVO> syncQualitative(@RequestBody @Valid MonthlyQuantSyncReqDTO reqDTO) {
        return success(monthlyScoreTaskService.syncQualitativeScoresToFangyun(reqDTO.getScoringMonth()));
    }

    @Operation(summary = "从方云同步月度定量指标分数（回填到内部评分任务）",
            description = "依赖字典配置：FANGYUN_QUANT_SCHEME_MAP（roleType -> 方云schemeId）和 FANGYUN_INDEX_FIELD_MAP（fieldKey -> 方云indexId）")
    @PostMapping("/sync-fangyun-quant")
    @PermitAll
    public CommonResult<FangyunQuantSyncResultVO> syncFangyunQuant(@RequestBody @Valid MonthlyQuantSyncReqDTO reqDTO) {
        return success(monthlyScoreTaskService.syncFangyunQuantScores(reqDTO.getScoringMonth()));
    }
}
