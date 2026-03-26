-- ========================================
-- 修复逻辑删除唯一约束问题
-- 日期：2026-03-23
-- 问题：当多条相同 role_type/code 的记录被逻辑删除时，唯一约束 (xxx, deleted) 会冲突
-- 解决：使用 PostgreSQL 条件性唯一索引，只对 deleted=0 的记录生效
-- ========================================

-- 1. t_cmel_metric_role 表
-- 删除旧的唯一约束
ALTER TABLE t_cmel_metric_role DROP CONSTRAINT IF EXISTS uk_metric_role_type;
-- 创建条件性唯一索引（只对未删除的记录生效）
CREATE UNIQUE INDEX IF NOT EXISTS uk_metric_role_type ON t_cmel_metric_role(role_type) WHERE deleted = 0;

-- 2. t_cmel_metric_def 表
ALTER TABLE t_cmel_metric_def DROP CONSTRAINT IF EXISTS uk_metric_def_code;
CREATE UNIQUE INDEX IF NOT EXISTS uk_metric_def_code ON t_cmel_metric_def(code) WHERE deleted = 0;

-- 3. t_cmel_metric_role_item 表
ALTER TABLE t_cmel_metric_role_item DROP CONSTRAINT IF EXISTS uk_metric_role_item;
CREATE UNIQUE INDEX IF NOT EXISTS uk_metric_role_item ON t_cmel_metric_role_item(role_id, metric_def_id) WHERE deleted = 0;

-- 4. t_cmel_metric_scheme 表
ALTER TABLE t_cmel_metric_scheme DROP CONSTRAINT IF EXISTS uk_metric_scheme_code;
ALTER TABLE t_cmel_metric_scheme DROP CONSTRAINT IF EXISTS uk_metric_scheme_role_version;
CREATE UNIQUE INDEX IF NOT EXISTS uk_metric_scheme_code ON t_cmel_metric_scheme(scheme_code) WHERE deleted = 0;
CREATE UNIQUE INDEX IF NOT EXISTS uk_metric_scheme_role_version ON t_cmel_metric_scheme(role_type, version) WHERE deleted = 0;

-- 5. t_cmel_monthly_score_task 表
ALTER TABLE t_cmel_monthly_score_task DROP CONSTRAINT IF EXISTS uk_monthly_task;
CREATE UNIQUE INDEX IF NOT EXISTS uk_monthly_task ON t_cmel_monthly_score_task(scoring_month, assessee_code) WHERE deleted = 0;

-- 6. t_cmel_task_metric_bind 表
ALTER TABLE t_cmel_task_metric_bind DROP CONSTRAINT IF EXISTS uk_task_metric_bind_task;
CREATE UNIQUE INDEX IF NOT EXISTS uk_task_metric_bind_task ON t_cmel_task_metric_bind(task_id) WHERE deleted = 0;

-- ========================================
-- 验证脚本（执行后检查索引是否创建成功）
-- ========================================
-- SELECT indexname, indexdef FROM pg_indexes 
-- WHERE tablename IN ('t_cmel_metric_role', 't_cmel_metric_def', 't_cmel_metric_role_item', 
--                      't_cmel_metric_scheme', 't_cmel_monthly_score_task', 't_cmel_task_metric_bind')
-- AND indexname LIKE 'uk_%';
