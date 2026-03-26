-- `data-cube`.m_basic_scheme_calculate_index definition

CREATE TABLE `m_basic_scheme_calculate_index` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `scheme_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案id',
  `org_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '企业编号id',
  `scheme_calculate_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案计算记录id',
  `calculate_detail_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案计算明细id',
  `calculate_mode` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '计算方式（1：按员工数据统计；2：按照节点统计；3：按项目数据统计）',
  `index_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标id',
  `index_score` varchar(120) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '指标值',
  `index_normalization_score` decimal(16,2) NOT NULL DEFAULT '0.00' COMMENT '指标归一化得分',
  `index_original_score` decimal(16,2) NOT NULL DEFAULT '0.00' COMMENT '指标原始得分',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `index_weight` decimal(6,2) DEFAULT NULL COMMENT '指标权重',
  `formula` varchar(1800) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '高级方案计算对应指标的计算公式',
  PRIMARY KEY (`id`),
  KEY `scheme_calculate_id_IDX` (`scheme_calculate_id`) USING BTREE,
  KEY `idx_calculate_detail_id_index_id` (`calculate_detail_id`,`index_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='绩效方案指标得分记录表';


-- Sample data
|id                 |scheme_id                       |org_id             |scheme_calculate_id|calculate_detail_id|calculate_mode|index_id            |index_score|index_normalization_score|index_original_score|create_time        |update_time        |index_weight|formula|
|-------------------|--------------------------------|-------------------|-------------------|-------------------|--------------|--------------------|-----------|-------------------------|--------------------|-------------------|-------------------|------------|-------|
|ZlVQQmFOULOrzmFDwvS|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|8FxOtJQxfLoMfunrIFr|1             |i86yL2q9Clls8x1oZcDM|75.333565  |75.33                    |75.33               |2026-03-26 16:20:07|2026-03-26 16:20:07|50          |       |
|6nBMXUuNdwFG0cry44B|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|8FxOtJQxfLoMfunrIFr|1             |i8SHRtUikErxpiGjJTcD|21.0       |0                        |0                   |2026-03-26 16:20:07|2026-03-26 16:20:07|            |       |
|kHPtffwuDxMxUpH4xxu|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|8FxOtJQxfLoMfunrIFr|1             |iB9o3pV2Qihxzcnk3Mpz|0.0        |100                      |0                   |2026-03-26 16:20:07|2026-03-26 16:20:07|50          |       |
|zgc1e5nfUDbGKnAEWuV|0d322900506b4339801b0bd8c157413c|XxCT0m3IFu1xYFVXMNV|Ij7vXZmFDIY2K5oHIuH|8FxOtJQxfLoMfunrIFr|1             |iQOjHLoqqi93RGutkIjS|201.800556 |0                        |0                   |2026-03-26 16:20:07|2026-03-26 16:20:07|            |       |
