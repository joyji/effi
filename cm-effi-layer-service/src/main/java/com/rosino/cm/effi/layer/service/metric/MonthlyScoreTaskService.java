package com.rosino.cm.effi.layer.service.metric;

import com.rosino.cm.effi.layer.common.dto.metric.MonthlyQuantSyncReqDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyScoreSaveReqDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MonthlyTaskInitiateReqDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricQuantSyncResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricTaskPushResultVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyAssesseeVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreDetailVO;
import com.rosino.cm.effi.layer.common.vo.metric.MonthlyScoreTaskVO;
import com.rosino.cm.effi.layer.common.vo.metric.QualitativeSyncResultVO;

import java.util.List;

public interface MonthlyScoreTaskService {

    /** PC端：批量创建月度评分任务（事务性操作，不包含推送） */
    MetricTaskPushResultVO createMonthlyTasks(MonthlyTaskInitiateReqDTO reqDTO);

    /** PC端：推送企微通知（非事务性，最佳努力，失败不影响已创建任务） */
    void pushMonthlyTaskNotifications(String scoringMonth, MetricTaskPushResultVO result);

    /** PC端：按月份查询所有评分任务列表 */
    List<MonthlyScoreTaskVO> getMonthlyTaskList(String scoringMonth);

    /** PC端：查看某人某月评分详情（按分类分组） */
    MonthlyScoreDetailVO getMonthlyScoreDetail(Long monthlyTaskId);

    /** PC端：同步月度定量分数（从外部DB） */
    MetricQuantSyncResultVO syncMonthlyQuantScores(MonthlyQuantSyncReqDTO reqDTO);

    /** PC端：同步定性分数到方云 */
    QualitativeSyncResultVO syncQualitativeScoresToFangyun(String scoringMonth);

    /** H5端：评分人查看自己的待评列表 */
    List<MonthlyAssesseeVO> getAssesseesForScorer(String scorerCode, String scoringMonth);

    /** H5端：获取某被考核人的定性指标评分表单 */
    MonthlyScoreDetailVO getQualitativeItemsForScoring(Long monthlyTaskId);

    /** H5端：提交定性评分 */
    void saveQualitativeScores(MonthlyScoreSaveReqDTO reqDTO);

    /** H5端：获取已推送的月份列表（去重） */
    List<String> getPushedMonthList();
}
