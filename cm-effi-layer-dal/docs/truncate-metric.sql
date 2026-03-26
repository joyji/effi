-- ========================================
-- Effi 指标配置系统 - 清空表数据（PostgreSQL）
-- 日期：2026-03-20
-- 说明：清空所有指标相关表数据，并重置序列
-- 注意：按外键依赖顺序，先清子表，后清主表
-- ========================================

-- 1. 清空方案明细表（依赖 t_cmel_metric_scheme）
TRUNCATE TABLE t_cmel_metric_scheme_item RESTART IDENTITY;

-- 2. 清空指标方案版本表
TRUNCATE TABLE t_cmel_metric_scheme RESTART IDENTITY;

-- 3. 清空角色-指标关联表（依赖 t_cmel_metric_role、t_cmel_metric_def）
TRUNCATE TABLE t_cmel_metric_role_item RESTART IDENTITY;

-- 4. 清空指标定义表
TRUNCATE TABLE t_cmel_metric_def RESTART IDENTITY;

-- 5. 清空指标角色表
TRUNCATE TABLE t_cmel_metric_role RESTART IDENTITY;

-- 重置序列（与 RESTART IDENTITY 等效，也可单独执行）
-- ALTER SEQUENCE t_cmel_metric_scheme_item_id_seq RESTART WITH 1;
-- ALTER SEQUENCE t_cmel_metric_scheme_id_seq RESTART WITH 1;
-- ALTER SEQUENCE t_cmel_metric_role_item_id_seq RESTART WITH 1;
-- ALTER SEQUENCE t_cmel_metric_def_id_seq RESTART WITH 1;
-- ALTER SEQUENCE t_cmel_metric_role_id_seq RESTART WITH 1;
