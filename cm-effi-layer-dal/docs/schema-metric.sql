-- ========================================
-- Effi 指标配置系统 - 数据库表设计（PostgreSQL）
-- 日期：2026-03-19
-- 说明：支持通用指标库 + 角色关联 + 方案版本化
-- ========================================

-- 1. 指标定义表（通用指标库）
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_def_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_metric_def (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_metric_def_id_seq') PRIMARY KEY,
    code VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    metric_type VARCHAR(32) NOT NULL,
    editable SMALLINT NOT NULL DEFAULT 0,
    field_key VARCHAR(64),
    input_range_min NUMERIC(10,2),
    input_range_max NUMERIC(10,2),
    input_range_step NUMERIC(10,2),
    allow_null SMALLINT DEFAULT 0,
    calc_formula TEXT,
    score_standard TEXT,
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED',
    remark VARCHAR(512),
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);
-- 条件性唯一索引：只对未删除的记录生效，避免逻辑删除时唯一约束冲突
CREATE UNIQUE INDEX uk_metric_def_code ON t_cmel_metric_def(code) WHERE deleted = 0;

COMMENT ON TABLE t_cmel_metric_def IS '指标定义表（通用指标库）';
COMMENT ON COLUMN t_cmel_metric_def.id IS '主键ID';
COMMENT ON COLUMN t_cmel_metric_def.code IS '指标唯一编码（如attendance、delivery_quality）';
COMMENT ON COLUMN t_cmel_metric_def.name IS '指标名称';
COMMENT ON COLUMN t_cmel_metric_def.metric_type IS '指标类型：QUANTITATIVE（定量）、QUALITATIVE（定性）';
COMMENT ON COLUMN t_cmel_metric_def.editable IS '是否可编辑（定量通常为false，定性为true）';
COMMENT ON COLUMN t_cmel_metric_def.field_key IS '定性指标对应的字段key（如 delivery_quality_score）';
COMMENT ON COLUMN t_cmel_metric_def.input_range_min IS '输入范围-最小值';
COMMENT ON COLUMN t_cmel_metric_def.input_range_max IS '输入范围-最大值';
COMMENT ON COLUMN t_cmel_metric_def.input_range_step IS '输入范围-步长（1表示整数，0.1表示一位小数）';
COMMENT ON COLUMN t_cmel_metric_def.allow_null IS '是否允许空值';
COMMENT ON COLUMN t_cmel_metric_def.calc_formula IS '计算公式说明';
COMMENT ON COLUMN t_cmel_metric_def.score_standard IS '评分标准说明';
COMMENT ON COLUMN t_cmel_metric_def.status IS '状态：ENABLED（启用）、DISABLED（禁用）';
COMMENT ON COLUMN t_cmel_metric_def.deleted IS '是否删除（软删除标记）';

CREATE INDEX idx_metric_def_metric_type ON t_cmel_metric_def(metric_type);
CREATE INDEX idx_metric_def_status ON t_cmel_metric_def(status);


-- 2. 指标角色表
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_role_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_metric_role (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_metric_role_id_seq') PRIMARY KEY,
    role_type VARCHAR(32) NOT NULL,
    role_name VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ENABLED',
    remark VARCHAR(512),
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);
-- 条件性唯一索引：只对未删除的记录生效，避免逻辑删除时唯一约束冲突
CREATE UNIQUE INDEX uk_metric_role_type ON t_cmel_metric_role(role_type) WHERE deleted = 0;

COMMENT ON TABLE t_cmel_metric_role IS '指标角色表';
COMMENT ON COLUMN t_cmel_metric_role.id IS '主键ID';
COMMENT ON COLUMN t_cmel_metric_role.role_type IS '角色类型编码（如RD、QA、PM）';
COMMENT ON COLUMN t_cmel_metric_role.role_name IS '角色名称（如"研发"、"测试"、"产品"）';
COMMENT ON COLUMN t_cmel_metric_role.status IS '状态：ENABLED（启用）、DISABLED（禁用）';
COMMENT ON COLUMN t_cmel_metric_role.deleted IS '是否删除（软删除标记）';


-- 3. 角色-指标关联表（角色当前指标模板，可编辑）
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_role_item_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_metric_role_item (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_metric_role_item_id_seq') PRIMARY KEY,
    role_id BIGINT NOT NULL,
    metric_def_id BIGINT NOT NULL,
    category_code VARCHAR(64) NOT NULL,
    category_name VARCHAR(128) NOT NULL,
    category_total_weight VARCHAR(32),
    weight NUMERIC(10,2) NOT NULL,
    display_order INTEGER NOT NULL,
    enabled SMALLINT NOT NULL DEFAULT 1,
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);
-- 条件性唯一索引：只对未删除的记录生效，避免逻辑删除时唯一约束冲突
CREATE UNIQUE INDEX uk_metric_role_item ON t_cmel_metric_role_item(role_id, metric_def_id) WHERE deleted = 0;

COMMENT ON TABLE t_cmel_metric_role_item IS '角色-指标关联表（角色当前指标模板）';
COMMENT ON COLUMN t_cmel_metric_role_item.id IS '主键ID';
COMMENT ON COLUMN t_cmel_metric_role_item.role_id IS '角色ID';
COMMENT ON COLUMN t_cmel_metric_role_item.metric_def_id IS '指标定义ID';
COMMENT ON COLUMN t_cmel_metric_role_item.category_code IS '分类编码（如basic、capability、additional）';
COMMENT ON COLUMN t_cmel_metric_role_item.category_name IS '分类名称（如"基础指标"、"岗位能力指标"）';
COMMENT ON COLUMN t_cmel_metric_role_item.category_total_weight IS '分类总权重描述（如"20%"、"+/-10%"）';
COMMENT ON COLUMN t_cmel_metric_role_item.weight IS '权重（数值，附加项可为0）';
COMMENT ON COLUMN t_cmel_metric_role_item.display_order IS '展示顺序';
COMMENT ON COLUMN t_cmel_metric_role_item.enabled IS '是否启用';
COMMENT ON COLUMN t_cmel_metric_role_item.deleted IS '是否删除（软删除标记）';

CREATE INDEX idx_metric_role_item_role_id ON t_cmel_metric_role_item(role_id);
CREATE INDEX idx_metric_role_item_metric_def_id ON t_cmel_metric_role_item(metric_def_id);
CREATE INDEX idx_metric_role_item_display_order ON t_cmel_metric_role_item(display_order);


-- 4. 指标方案版本表（发布后的只读版本）
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_scheme_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_metric_scheme (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_metric_scheme_id_seq') PRIMARY KEY,
    scheme_code VARCHAR(64) NOT NULL,
    scheme_name VARCHAR(256) NOT NULL,
    role_type VARCHAR(32) NOT NULL,
    version INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMP,
    published_by VARCHAR(64),
    remark VARCHAR(512),
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);
-- 条件性唯一索引：只对未删除的记录生效，避免逻辑删除时唯一约束冲突
CREATE UNIQUE INDEX uk_metric_scheme_code ON t_cmel_metric_scheme(scheme_code) WHERE deleted = 0;
CREATE UNIQUE INDEX uk_metric_scheme_role_version ON t_cmel_metric_scheme(role_type, version) WHERE deleted = 0;

COMMENT ON TABLE t_cmel_metric_scheme IS '指标方案版本表';
COMMENT ON COLUMN t_cmel_metric_scheme.id IS '主键ID';
COMMENT ON COLUMN t_cmel_metric_scheme.scheme_code IS '方案编码（如RD_2026Q1_v1）';
COMMENT ON COLUMN t_cmel_metric_scheme.scheme_name IS '方案名称（如"研发指标方案 2026Q1 版本1"）';
COMMENT ON COLUMN t_cmel_metric_scheme.role_type IS '角色类型编码（如RD、QA、PM）';
COMMENT ON COLUMN t_cmel_metric_scheme.version IS '版本号（同一角色下自增）';
COMMENT ON COLUMN t_cmel_metric_scheme.status IS '状态：DRAFT（草稿）、PUBLISHED（已发布）、ARCHIVED（已归档）';
COMMENT ON COLUMN t_cmel_metric_scheme.published_at IS '发布时间';
COMMENT ON COLUMN t_cmel_metric_scheme.published_by IS '发布人';
COMMENT ON COLUMN t_cmel_metric_scheme.deleted IS '是否删除（软删除标记）';

CREATE INDEX idx_metric_scheme_role_type ON t_cmel_metric_scheme(role_type);
CREATE INDEX idx_metric_scheme_status ON t_cmel_metric_scheme(status);


-- 5. 指标方案明细表（快照，冗余存储完整指标配置）
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_scheme_item_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_metric_scheme_item (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_metric_scheme_item_id_seq') PRIMARY KEY,
    scheme_id BIGINT NOT NULL,
    code VARCHAR(64) NOT NULL,
    name VARCHAR(128) NOT NULL,
    metric_type VARCHAR(32) NOT NULL,
    editable SMALLINT NOT NULL DEFAULT 0,
    field_key VARCHAR(64),
    input_range_min NUMERIC(10,2),
    input_range_max NUMERIC(10,2),
    input_range_step NUMERIC(10,2),
    allow_null SMALLINT DEFAULT 0,
    calc_formula TEXT,
    score_standard TEXT,
    category_code VARCHAR(64) NOT NULL,
    category_name VARCHAR(128) NOT NULL,
    category_total_weight VARCHAR(32),
    weight NUMERIC(10,2) NOT NULL,
    display_order INTEGER NOT NULL,
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

COMMENT ON TABLE t_cmel_metric_scheme_item IS '指标方案明细表（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.id IS '主键ID';
COMMENT ON COLUMN t_cmel_metric_scheme_item.scheme_id IS '方案ID';
COMMENT ON COLUMN t_cmel_metric_scheme_item.code IS '指标编码（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.name IS '指标名称（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.metric_type IS '指标类型（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.editable IS '是否可编辑（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.field_key IS '字段key（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.category_code IS '分类编码（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.category_name IS '分类名称（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.category_total_weight IS '分类总权重描述（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.weight IS '权重（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.display_order IS '展示顺序（快照）';
COMMENT ON COLUMN t_cmel_metric_scheme_item.deleted IS '是否删除（软删除标记）';

CREATE INDEX idx_metric_scheme_item_scheme_id ON t_cmel_metric_scheme_item(scheme_id);
CREATE INDEX idx_metric_scheme_item_display_order ON t_cmel_metric_scheme_item(display_order);

-- 6. 任务与指标方案绑定表
CREATE SEQUENCE IF NOT EXISTS t_cmel_task_metric_bind_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_task_metric_bind (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_task_metric_bind_id_seq') PRIMARY KEY,
    task_id BIGINT NOT NULL,
    scheme_id BIGINT NOT NULL,
    role_type VARCHAR(32) NOT NULL,
    scheme_version INTEGER NOT NULL,
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);
-- 条件性唯一索引：只对未删除的记录生效，避免逻辑删除时唯一约束冲突
CREATE UNIQUE INDEX uk_task_metric_bind_task ON t_cmel_task_metric_bind(task_id) WHERE deleted = 0;

COMMENT ON TABLE t_cmel_task_metric_bind IS '评分任务与指标方案绑定表';
COMMENT ON COLUMN t_cmel_task_metric_bind.task_id IS '任务ID';
COMMENT ON COLUMN t_cmel_task_metric_bind.scheme_id IS '发布方案ID';
COMMENT ON COLUMN t_cmel_task_metric_bind.role_type IS '绑定时角色类型快照';
COMMENT ON COLUMN t_cmel_task_metric_bind.scheme_version IS '绑定时方案版本快照';

CREATE INDEX idx_task_metric_bind_scheme_id ON t_cmel_task_metric_bind(scheme_id);

-- 7. 任务指标评分表
CREATE SEQUENCE IF NOT EXISTS t_cmel_task_metric_score_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_task_metric_score (
    id BIGINT NOT NULL DEFAULT nextval('t_cmel_task_metric_score_id_seq') PRIMARY KEY,
    task_id BIGINT NOT NULL,
    scheme_id BIGINT NOT NULL,
    metric_code VARCHAR(64) NOT NULL,
    field_key VARCHAR(64),
    metric_type VARCHAR(32) NOT NULL,
    score NUMERIC(10,2) NOT NULL,
    comment VARCHAR(1024),
    score_source VARCHAR(32) NOT NULL DEFAULT 'MANUAL',
    creator VARCHAR(64),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted SMALLINT NOT NULL DEFAULT 0
);

COMMENT ON TABLE t_cmel_task_metric_score IS '评分任务指标分值表';
COMMENT ON COLUMN t_cmel_task_metric_score.task_id IS '任务ID';
COMMENT ON COLUMN t_cmel_task_metric_score.scheme_id IS '方案ID';
COMMENT ON COLUMN t_cmel_task_metric_score.metric_code IS '指标编码';
COMMENT ON COLUMN t_cmel_task_metric_score.field_key IS '定性字段key';
COMMENT ON COLUMN t_cmel_task_metric_score.metric_type IS '指标类型';
COMMENT ON COLUMN t_cmel_task_metric_score.score IS '分数';
COMMENT ON COLUMN t_cmel_task_metric_score.score_source IS '分数来源: MANUAL-手动评分, EXTERNAL_SYNC-外部同步';

CREATE INDEX idx_task_metric_score_task_id ON t_cmel_task_metric_score(task_id);
CREATE INDEX idx_task_metric_score_scheme_id ON t_cmel_task_metric_score(scheme_id);

-- 8. 月度评分任务表
CREATE SEQUENCE IF NOT EXISTS t_cmel_monthly_score_task_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_monthly_score_task (
                                                         id              BIGINT NOT NULL DEFAULT nextval('t_cmel_monthly_score_task_id_seq') PRIMARY KEY,
                                                         scoring_month   VARCHAR(7) NOT NULL,
                                                         assessee_code   VARCHAR(64) NOT NULL,
                                                         assessee_name   VARCHAR(128) NOT NULL,
                                                         scorer_code     VARCHAR(64) NOT NULL,
                                                         scorer_name     VARCHAR(128) NOT NULL,
                                                         scheme_id       BIGINT NOT NULL,
                                                         role_type       VARCHAR(32) NOT NULL,
                                                         scoring_status  VARCHAR(32) NOT NULL DEFAULT 'PENDING',
                                                         pushed_at       TIMESTAMP,
                                                         completed_at    TIMESTAMP,
                                                         creator         VARCHAR(64),
                                                         create_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                         updater         VARCHAR(64),
                                                         update_time     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                                         deleted         SMALLINT NOT NULL DEFAULT 0
);
-- 条件性唯一索引：只对未删除的记录生效，避免逻辑删除时唯一约束冲突
CREATE UNIQUE INDEX uk_monthly_task ON t_cmel_monthly_score_task(scoring_month, assessee_code) WHERE deleted = 0;

COMMENT ON TABLE t_cmel_monthly_score_task IS '月度评分任务表';
COMMENT ON COLUMN t_cmel_monthly_score_task.id IS '主键ID';
COMMENT ON COLUMN t_cmel_monthly_score_task.scoring_month IS '考核月份（如2026-02）';
COMMENT ON COLUMN t_cmel_monthly_score_task.assessee_code IS '被考核人 user_code';
COMMENT ON COLUMN t_cmel_monthly_score_task.assessee_name IS '被考核人姓名（快照）';
COMMENT ON COLUMN t_cmel_monthly_score_task.scorer_code IS '评分责任人 user_code';
COMMENT ON COLUMN t_cmel_monthly_score_task.scorer_name IS '评分责任人姓名（快照）';
COMMENT ON COLUMN t_cmel_monthly_score_task.scheme_id IS '绑定的已发布方案ID';
COMMENT ON COLUMN t_cmel_monthly_score_task.role_type IS '角色类型快照（RD/QA/PM）';
COMMENT ON COLUMN t_cmel_monthly_score_task.scoring_status IS '状态：PENDING（待推送）、SCORING（评分中）、COMPLETED（已完成）';
COMMENT ON COLUMN t_cmel_monthly_score_task.pushed_at IS '企微推送时间';
COMMENT ON COLUMN t_cmel_monthly_score_task.completed_at IS '评分完成时间';
COMMENT ON COLUMN t_cmel_monthly_score_task.deleted IS '是否删除（软删除标记）';

CREATE INDEX idx_monthly_task_scorer ON t_cmel_monthly_score_task(scorer_code, scoring_month);
CREATE INDEX idx_monthly_task_month ON t_cmel_monthly_score_task(scoring_month);
CREATE INDEX idx_monthly_task_scheme ON t_cmel_monthly_score_task(scheme_id);

CREATE TRIGGER trigger_monthly_score_task_update_time
    BEFORE UPDATE ON t_cmel_monthly_score_task
    FOR EACH ROW
EXECUTE FUNCTION update_metric_update_time();

-- 9. 指标任务推送日志表
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_task_push_log_id_seq;

CREATE TABLE IF NOT EXISTS t_cmel_metric_task_push_log (
       id BIGINT NOT NULL DEFAULT nextval('t_cmel_metric_task_push_log_id_seq') PRIMARY KEY,
       task_id BIGINT NOT NULL,
       period VARCHAR(32) NOT NULL,
       operator VARCHAR(64),
       trigger_time VARCHAR(32),
       total_count INTEGER,
       success_count INTEGER,
       fail_count INTEGER,
       fail_details TEXT,
       creator VARCHAR(64),
       create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
       updater VARCHAR(64),
       update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
       deleted SMALLINT NOT NULL DEFAULT 0
    );

COMMENT ON TABLE t_cmel_metric_task_push_log IS '指标任务推送日志表';
COMMENT ON COLUMN t_cmel_metric_task_push_log.id IS '主键ID';
COMMENT ON COLUMN t_cmel_metric_task_push_log.task_id IS '任务ID';
COMMENT ON COLUMN t_cmel_metric_task_push_log.period IS '考核周期';
COMMENT ON COLUMN t_cmel_metric_task_push_log.operator IS '操作人';
COMMENT ON COLUMN t_cmel_metric_task_push_log.trigger_time IS '触发时间';
COMMENT ON COLUMN t_cmel_metric_task_push_log.total_count IS '总数量';
COMMENT ON COLUMN t_cmel_metric_task_push_log.success_count IS '成功数量';
COMMENT ON COLUMN t_cmel_metric_task_push_log.fail_count IS '失败数量';
COMMENT ON COLUMN t_cmel_metric_task_push_log.fail_details IS '失败详情';
COMMENT ON COLUMN t_cmel_metric_task_push_log.deleted IS '是否删除（软删除标记）';

CREATE INDEX idx_metric_task_push_log_task_period ON t_cmel_metric_task_push_log(task_id, period);
CREATE INDEX idx_metric_task_push_log_operator ON t_cmel_metric_task_push_log(operator);

CREATE TRIGGER trigger_metric_task_push_log_update_time
    BEFORE UPDATE ON t_cmel_metric_task_push_log
    FOR EACH ROW
EXECUTE FUNCTION update_metric_update_time();
-- ========================================
-- 自动更新 update_time 的触发器
-- ========================================
CREATE OR REPLACE FUNCTION update_metric_update_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_metric_def_update_time
    BEFORE UPDATE ON t_cmel_metric_def
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();

CREATE TRIGGER trigger_metric_role_update_time
    BEFORE UPDATE ON t_cmel_metric_role
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();

CREATE TRIGGER trigger_metric_role_item_update_time
    BEFORE UPDATE ON t_cmel_metric_role_item
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();

CREATE TRIGGER trigger_metric_scheme_update_time
    BEFORE UPDATE ON t_cmel_metric_scheme
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();

CREATE TRIGGER trigger_metric_scheme_item_update_time
    BEFORE UPDATE ON t_cmel_metric_scheme_item
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();

CREATE TRIGGER trigger_task_metric_bind_update_time
    BEFORE UPDATE ON t_cmel_task_metric_bind
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();

CREATE TRIGGER trigger_task_metric_score_update_time
    BEFORE UPDATE ON t_cmel_task_metric_score
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();


-- ========================================
-- 建表说明
-- ========================================
-- 1. 所有表继承 BaseDO 的 deleted/creator/create_time/updater/update_time 字段
-- 2. 唯一索引都包含 deleted 字段，支持软删除后重新创建相同 code/roleType
-- 3. 方案版本表支持同一角色多版本（version 字段自增）
-- 4. 方案明细表冗余存储所有字段，保证历史方案不受后续配置修改影响
-- 5. 使用 SEQUENCE 实现主键自增，配合 MyBatis-Plus @KeySequence 注解
-- 6. 使用触发器实现 update_time 自动更新（PostgreSQL 不支持 ON UPDATE）


-- ========================================
-- 删除 Effi 指标配置系统 - 数据库表（PostgreSQL）
-- ========================================

-- 1. 先删除触发器
DROP TRIGGER IF EXISTS trigger_metric_def_update_time ON t_cmel_metric_def;
DROP TRIGGER IF EXISTS trigger_metric_role_update_time ON t_cmel_metric_role;
DROP TRIGGER IF EXISTS trigger_metric_role_item_update_time ON t_cmel_metric_role_item;
DROP TRIGGER IF EXISTS trigger_metric_scheme_update_time ON t_cmel_metric_scheme;
DROP TRIGGER IF EXISTS trigger_metric_scheme_item_update_time ON t_cmel_metric_scheme_item;
DROP TRIGGER IF EXISTS trigger_task_metric_bind_update_time ON t_cmel_task_metric_bind;
DROP TRIGGER IF EXISTS trigger_task_metric_score_update_time ON t_cmel_task_metric_score;
DROP TRIGGER IF EXISTS trigger_monthly_score_task_update_time ON t_cmel_monthly_score_task;
DROP TRIGGER IF EXISTS trigger_metric_task_push_log_update_time ON t_cmel_metric_task_push_log;

-- 2. 删除触发器函数
DROP FUNCTION IF EXISTS update_metric_update_time();

-- 3. 删除表（注意顺序：先删除有依赖关系的子表）
DROP TABLE IF EXISTS t_cmel_metric_role_item;
DROP TABLE IF EXISTS t_cmel_metric_scheme_item;
DROP TABLE IF EXISTS t_cmel_task_metric_bind;
DROP TABLE IF EXISTS t_cmel_task_metric_score;
DROP TABLE IF EXISTS t_cmel_metric_task_push_log;
DROP TABLE IF EXISTS t_cmel_monthly_score_task;
DROP TABLE IF EXISTS t_cmel_metric_def;
DROP TABLE IF EXISTS t_cmel_metric_role;
DROP TABLE IF EXISTS t_cmel_metric_scheme;

-- 4. 删除序列
DROP SEQUENCE IF EXISTS t_cmel_metric_def_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_metric_role_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_metric_role_item_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_metric_scheme_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_metric_scheme_item_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_task_metric_bind_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_task_metric_score_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_monthly_score_task_id_seq;
DROP SEQUENCE IF EXISTS t_cmel_metric_task_push_log_id_seq;