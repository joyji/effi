-- 创建缺失的序列和表以修复 org.springframework.jdbc.BadSqlGrammarException 错误

-- 创建序列
CREATE SEQUENCE IF NOT EXISTS t_cmel_metric_task_push_log_id_seq;

-- 创建表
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

-- 添加表注释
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

-- 创建索引
CREATE INDEX idx_metric_task_push_log_task_period ON t_cmel_metric_task_push_log(task_id, period);
CREATE INDEX idx_metric_task_push_log_operator ON t_cmel_metric_task_push_log(operator);

-- 创建触发器（如果不存在）
CREATE OR REPLACE FUNCTION update_metric_update_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.update_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER IF NOT EXISTS trigger_metric_task_push_log_update_time
    BEFORE UPDATE ON t_cmel_metric_task_push_log
    FOR EACH ROW
    EXECUTE FUNCTION update_metric_update_time();