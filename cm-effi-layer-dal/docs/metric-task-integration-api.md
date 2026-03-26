# 评分任务指标对接 API（integration-hook）

## 1) 绑定任务方案

- `POST /layer/metric-task/bind-scheme`
- 请求体：

```json
{
  "taskId": 10001,
  "schemeId": 20001
}
```

- 校验规则：
  - `schemeId` 必须存在
  - `scheme.status` 必须为 `PUBLISHED`
  - 同一 `taskId` 重复绑定会覆盖旧绑定

## 2) 任务指标详情（按方案快照渲染）

- `GET /layer/metric-task/detail?taskId=10001`
- 返回体（示例）：

```json
{
  "code": 0,
  "data": {
    "taskId": 10001,
    "schemeId": 20001,
    "schemeName": "研发指标方案 v3",
    "roleType": "RD",
    "schemeVersion": 3,
    "quantitativeItems": [
      {
        "metricCode": "attendance",
        "metricName": "出勤率",
        "metricType": "QUANTITATIVE",
        "fieldKey": null,
        "categoryCode": "basic",
        "categoryName": "基础指标",
        "weight": 20,
        "displayOrder": 1,
        "score": 96.5,
        "comment": null
      }
    ],
    "qualitativeItems": [
      {
        "metricCode": "delivery_quality",
        "metricName": "交付质量",
        "metricType": "QUALITATIVE",
        "fieldKey": "delivery_quality_score",
        "categoryCode": "capability",
        "categoryName": "岗位能力",
        "weight": 30,
        "displayOrder": 4,
        "score": 92,
        "comment": "按期上线，返工较少"
      }
    ]
  }
}
```

## 3) 评分提交（定量/定性）

- `POST /layer/metric-task/save-scores`
- 请求体：

```json
{
  "taskId": 10001,
  "scores": [
    {
      "metricCode": "attendance",
      "fieldKey": null,
      "metricType": "QUANTITATIVE",
      "score": 96.5,
      "comment": ""
    },
    {
      "metricCode": "delivery_quality",
      "fieldKey": "delivery_quality_score",
      "metricType": "QUALITATIVE",
      "score": 92,
      "comment": "按期上线，返工较少"
    }
  ]
}
```

- 校验规则：
  - 任务必须已绑定方案
  - `metricCode` 必须属于该方案快照
  - 当前实现为“全量覆盖保存”：同 `taskId` 旧分数会先删除再写入

## 4) 联调用例（最小回归集）

1. **跨版本绑定**
   - 任务先绑定 `v2`，再切到 `v3`，确认详情返回 `schemeVersion=3` 且明细来自 `v3`。
2. **历史任务稳定性**
   - 任务 A 绑定 `v2` 后，发布 `v3`，不重新绑定任务 A，确认 A 详情仍读取 `v2` 快照。
3. **缺失定量值**
   - 仅提交定性分，详情里定量项 `score` 返回 `null`。
4. **定性重复提交覆盖**
   - 两次调用 `save-scores`，第二次修改 comment，确认详情显示最新 comment。
5. **非法指标拦截**
   - 提交不存在于方案快照的 `metricCode`，接口应失败并提示错误。

## 5) 手动触发月度推送

- `POST /layer/metric-task/trigger-monthly-push`
- 请求体：

```json
{
  "taskId": 10001,
  "period": "2026-03",
  "forceTrigger": false
}
```

- 字典配置：
  - `METRIC_TASK_PUSH_PLAN/ENABLE`：`1` 开启推送
  - `METRIC_TASK_PUSH_PLAN/DAY_OF_MONTH`：每月触发日
  - `METRIC_TASK_PUSH_PLAN/TIME`：触发时间（`HH:mm`）
  - `METRIC_TASK_PUSH_PLAN/LINK_TEMPLATE`：企微跳转链接模板（支持 `{taskId}`、`{period}` 占位）
  - `METRIC_TASK_PUSH_RECEIVER/*`：评分负责人 `oneId`（`dict_code`）
- 响应体包含总数、成功数、失败数及失败明细。
- 同一 `taskId + period` 幂等防重。

## 6) 定量指标同步回填

- `POST /layer/metric-task/sync-quant-scores`
- 请求体：

```json
{
  "taskId": 10001,
  "onlyMetricCodes": [
    "attendance"
  ]
}
```

- 行为：
  - 从外部表 `t_cmel_external_quant_score` 按 `taskId + metricCode` 读取定量分值（同指标取最新）。
  - 回填内部评分表 `t_cmel_task_metric_score` 的定量记录。
  - 未命中外部数据时写入空分值（前端显示 `-`）。
- 响应体按指标返回 `SUCCESS/FAIL/MISS` 明细与汇总统计。

## 7) 补充回归场景

1. **推送窗口校验**
   - 非窗口时间触发，`forceTrigger=false` 应拒绝。
2. **推送幂等**
   - 同 `taskId + period` 重复触发应拦截。
3. **定量同步未命中**
   - 外部表无对应记录时，内部分值为 `null`，状态为 `MISS`。
4. **定量同步并发**
   - 多次并发点击“同步数据”不出现重复脏写。
5. **同步后详情刷新**
   - 同步成功后再次查询详情，定量分值即时可见。

