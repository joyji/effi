-- `data-cube`.t_cmel_subjective_score definition

CREATE TABLE `t_cmel_subjective_score` (
  `id` bigint unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `one_id` varchar(64) NOT NULL COMMENT 'oneID，人员唯一标识',
  `account_id` varchar(64) NOT NULL COMMENT '域账号',
  `behavior_score` int DEFAULT '0' COMMENT '行为规范得分',
  `delivery_quality_score` int DEFAULT '0' COMMENT '交付质量得分',
  `innovation_contribution_score` int DEFAULT '0' COMMENT '创新与贡献分',
  `major_issue_score` int DEFAULT '0' COMMENT '重大问题分（建议扣分存负值）',
  `team_management_score` int DEFAULT '0' COMMENT '团队管理分',
  `evaluation_date` date NOT NULL COMMENT '评分日期（年月日）',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_one_date` (`one_id`,`evaluation_date`) COMMENT '每人每天只能有一条评分记录',
  KEY `idx_evaluation_date` (`evaluation_date`)
)
COMMENT ON TABLE t_cmel_subjective_score IS '人才评估得分表';
