-- `data-cube`.m_basic_scheme_calculate_detail definition

CREATE TABLE `m_basic_scheme_calculate_detail` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `scheme_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案id',
  `org_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '企业编号id',
  `scheme_calculate_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案计算记录id',
  `calculate_mode` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '计算方式（1：按员工数据统计；2：按照节点统计；3：按项目数据统计）',
  `data_id` varchar(240) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据id（计算数据是员工，data_id是员工编号；计算数据是项目，data_id是项目id；计算数据是节点，data_id是节点id）',
  `data_name` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '数据名称（计算数据是员工，data_name是员工姓名；计算数据是项目，data_name是项目名称；计算数据是节点，data_name是节点名称）',
  `parent_node_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '统计数据父节点id',
  `parent_node_name` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '节点名称',
  `original_score` decimal(16,2) DEFAULT NULL COMMENT '原始得分',
  `final_score` decimal(16,2) DEFAULT NULL COMMENT '最终得分（原始得分*修正系数）',
  `ranking` int NOT NULL DEFAULT '0' COMMENT '排名',
  `adjust_coefficient` decimal(16,2) NOT NULL DEFAULT '100.00' COMMENT '修正系数（单位：%）',
  `formula` varchar(400) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '计算公式',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_d_scheme_data_calculate` (`scheme_id`,`data_id`,`scheme_calculate_id`) USING BTREE,
  KEY `idx_scheme_calculate_data` (`scheme_calculate_id`,`data_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='绩效方案计算明细';

-- Sample data
|id                 |scheme_id                       |org_id             |scheme_calculate_id|calculate_mode|data_id     |data_name|parent_node_id     |parent_node_name|original_score|final_score|ranking|adjust_coefficient|formula|create_time        |update_time        |
|-------------------|--------------------------------|-------------------|-------------------|--------------|------------|---------|-------------------|----------------|--------------|-----------|-------|------------------|-------|-------------------|-------------------|
|HxI0JOVNHIbzJzgU72E|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|1             |ex-caotan   |曹探       |2237957202809737504|产研一室            |88.25         |88.25      |2      |100               |       |2026-03-26 16:20:07|2026-03-26 16:20:07|
|mktNEdejdIzmDbTR51P|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|1             |ex-lijinpeng|李金鹏      |2237957202809737504|产研一室            |81.6          |81.6       |5      |100               |       |2026-03-26 16:20:07|2026-03-26 16:20:07|
|8FxOtJQxfLoMfunrIFr|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|1             |wanfangfang |万芳芳      |2237957202809737504|产研一室            |87.67         |87.67      |3      |100               |       |2026-03-26 16:20:07|2026-03-26 16:20:07|
|vUdnDyZ6ECK8vo8n4B6|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|1             |wanghuifeng |王会峰      |2237957202809737504|产研一室            |88.88         |88.88      |1      |100               |       |2026-03-26 16:20:07|2026-03-26 16:20:07|
|bAy302o8hdrjXKwfATx|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|1             |wangtuanjie |王团结      |2237957202809737504|产研一室            |50            |50         |6      |100               |       |2026-03-26 16:20:07|2026-03-26 16:20:07|
|hCGn9CZewuRl1IbzEXt|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|1             |yupengyao   |于鹏耀      |2237957202809737504|产研一室            |86.53         |86.53      |4      |100               |       |2026-03-26 16:20:07|2026-03-26 16:20:07|
