-- `data-cube`.m_basic_scheme_calculate definition

CREATE TABLE `m_basic_scheme_calculate` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `org_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '企业编号',
  `scheme_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案id',
  `scheme_version` int NOT NULL COMMENT '绩效方案版本号',
  `status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '状态（1：待发布；2：已发布）',
  `calculate_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '计算状态（1：计算中；2：计算完成；3：计算失败）',
  `time_type` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '计算时间类型（1：月份；2：季度；3：半年；4：年度；5：自定义）',
  `time_cycle` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '记录计算时间类型具体值（月份：202311；季度：2023Q1；半年：2023H1；年度：2023；自定义：2023100520231104）',
  `year` varchar(4) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '年',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `calculate_mode` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '计算方式（1：按员工数据统计；2：按照节点统计；3：按项目数据统计）',
  `calculate_time` datetime NOT NULL COMMENT '计算时间',
  `finish_time` datetime DEFAULT NULL COMMENT '计算完成时间',
  `calculate_result_describe` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '计算结果描述',
  `create_by` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `created_time` datetime NOT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `delete_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '1' COMMENT '删除标识（1：正常；2：删除）',
  PRIMARY KEY (`id`),
  KEY `schemeId_timeType_timeCycle_IDX` (`scheme_id`,`time_type`,`time_cycle`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='绩效方案计算记录';

-- Sample data
|id                 |org_id             |scheme_id                       |scheme_version|status|calculate_status|time_type|time_cycle|year|start_time         |end_time           |calculate_mode|calculate_time     |finish_time        |calculate_result_describe|create_by|created_time       |update_by|update_time        |delete_flag|
|-------------------|-------------------|--------------------------------|--------------|------|----------------|---------|----------|----|-------------------|-------------------|--------------|-------------------|-------------------|-------------------------|---------|-------------------|---------|-------------------|-----------|
|Ij7vXZmFDIY2K5oHIuH|XxCT0m3IFu1xYFVXMNV|0d322900506b4339801b0bd8c157413c|5             |2     |2               |1        |202601    |2026|2026-01-01 00:00:00|2026-01-31 23:59:59|1             |2026-03-26 16:20:06|2026-03-26 16:20:07|计算成功                     |gyzladmin|2026-03-26 14:30:11|gyzladmin|2026-03-26 16:20:07|1          |
|hHwAo10eGmKkFpM9Ebe|XxCT0m3IFu1xYFVXMNV|0d322900506b4339801b0bd8c157413c|5             |1     |2               |1        |202602    |2026|2026-02-01 00:00:00|2026-02-28 23:59:59|1             |2026-03-26 16:38:56|2026-03-26 16:38:58|计算成功                     |gyzladmin|2026-03-26 16:38:56|         |2026-03-26 16:38:58|1          |
