-- `data-cube`.m_basic_scheme definition

CREATE TABLE `m_basic_scheme` (
  `id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '主键id',
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '绩效方案名称',
  `org_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '归属企业id',
  `parent_scheme_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '【弃用】父方案id（如果方案是挂在根节点，则赋值root）',
  `struct_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '动态统计结构id',
  `scheme_status` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '1' COMMENT '方案状态（1：未发布；2：已发布）',
  `evaluate_subject` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '评价主体（data：叶子数据；last：部门-末级；custom：部门-自定义；1：部门-1层；2：部门-2层；d：部门-d层（d是数字））',
  `calculate_mode` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '计算方式（1：基础方案；2：高级方案）',
  `weight_algorithm` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '权重算法;logistic：逻辑回归；randomforest：随机森林',
  `scheme_type` varchar(12) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '方案类型（ai：ai建模；expert：专家建模）',
  `weight` decimal(10,2) DEFAULT '100.00' COMMENT '默认加权',
  `version` int NOT NULL COMMENT '版本号',
  `create_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建人',
  `created_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改人',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `delete_flag` char(1) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT '1' COMMENT '删除标识（1：正常；2：删除）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='绩效方案';

-- Sample data
|id                              |name |org_id             |parent_scheme_id|struct_id          |scheme_status|evaluate_subject|calculate_mode|weight_algorithm|scheme_type|weight|version|create_by          |created_time       |update_by          |update_time        |delete_flag|
|--------------------------------|-----|-------------------|----------------|-------------------|-------------|----------------|--------------|----------------|-----------|------|-------|-------------------|-------------------|-------------------|-------------------|-----------|
|0d322900506b4339801b0bd8c157413c|T评价方案|XxCT0m3IFu1xYFVXMNV|                |k1SZhV7YgrMKVCsiWZ3|2            |data            |1             |logistic        |expert     |100   |5      |v4uTnIQP1FF8mSju5Cl|2026-03-26 14:29:41|v4uTnIQP1FF8mSju5Cl|2026-03-26 16:19:54|1          |
