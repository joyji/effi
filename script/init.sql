CREATE TABLE public.t_cmel_thank_you (
    id bigserial NOT NULL,                  -- 主键ID
    sender_one_id varchar(64) NOT NULL,     -- 发送人OneID
    sender_name varchar(64) NOT NULL,       -- 发送人姓名 (冗余存储)
    receiver_one_id varchar(64) NOT NULL,   -- 接收人OneID
    receiver_name varchar(64) NOT NULL,     -- 接收人姓名 (冗余存储)
    content text NULL,                      -- 感谢内容
    tags varchar(500) NULL,                 -- 标签列表 (JSON Array String)

    -- 基础字段
    creator varchar(64) NULL,               -- 创建人
    create_time timestamp DEFAULT CURRENT_TIMESTAMP NULL, -- 创建时间
    updater varchar(64) NULL,               -- 更新人
    update_time timestamp DEFAULT CURRENT_TIMESTAMP NULL, -- 更新时间
    deleted int2 DEFAULT 0 NULL,            -- 逻辑删除 (0:未删除, 1:已删除)

    CONSTRAINT t_cmel_thank_you_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_thank_sender ON public.t_cmel_thank_you USING btree (sender_one_id);
CREATE INDEX idx_thank_receiver ON public.t_cmel_thank_you USING btree (receiver_one_id);

COMMENT ON TABLE public.t_cmel_thank_you IS '感谢留言表';
COMMENT ON COLUMN public.t_cmel_thank_you.sender_one_id IS '发送人OneID';
COMMENT ON COLUMN public.t_cmel_thank_you.sender_name IS '发送人姓名';
COMMENT ON COLUMN public.t_cmel_thank_you.receiver_one_id IS '接收人OneID';
COMMENT ON COLUMN public.t_cmel_thank_you.receiver_name IS '接收人姓名';
COMMENT ON COLUMN public.t_cmel_thank_you.content IS '感谢内容';
COMMENT ON COLUMN public.t_cmel_thank_you.tags IS '标签列表(JSON)';

-- 页面访问埋点记录表
CREATE TABLE public.t_cmel_page_track (
    id bigserial NOT NULL,
    one_id varchar(64) NOT NULL,             -- 用户OneID
    user_name varchar(64) NULL,              -- 用户姓名 (冗余存储)
    page_name varchar(128) NOT NULL,         -- 页面名称
    page_url varchar(255) NOT NULL,          -- 页面路径

    -- 设备与环境信息 (解析 User-Agent)
    os_name varchar(64) NULL,                -- 操作系统 (如: Windows 11, iOS)
    browser_name varchar(64) NULL,           -- 浏览器 (如: Chrome, Safari)
    browser_version varchar(64) NULL,        -- 浏览器版本
    is_mobile int2 NULL,                     -- 是否手机 (0:否, 1:是)
    device_model varchar(128) NULL,          -- 设备型号

    -- 地理位置信息
    ip varchar(64) NULL,                     -- 客户端IP

    ua text NULL,                            -- 原始 User-Agent
    params jsonb NULL,                       -- 扩展参数

    -- 基础字段
    creator varchar(64) NULL,               -- 创建人
    create_time timestamp DEFAULT CURRENT_TIMESTAMP NULL, -- 创建时间
    updater varchar(64) NULL,               -- 更新人
    update_time timestamp DEFAULT CURRENT_TIMESTAMP NULL, -- 更新时间
    deleted int2 DEFAULT 0 NULL,            -- 逻辑删除 (0:未删除, 1:已删除)

    CONSTRAINT t_cmel_page_track_pkey PRIMARY KEY (id)
);

CREATE INDEX idx_page_track_one_id ON public.t_cmel_page_track (one_id);
CREATE INDEX idx_page_track_url ON public.t_cmel_page_track (page_url);

COMMENT ON TABLE public.t_cmel_page_track IS '页面访问埋点记录表';
COMMENT ON COLUMN public.t_cmel_page_track.page_name IS '页面名称';
COMMENT ON COLUMN public.t_cmel_page_track.page_url IS '页面路径';
COMMENT ON COLUMN public.t_cmel_page_track.os_name IS '操作系统';
COMMENT ON COLUMN public.t_cmel_page_track.browser_name IS '浏览器版本';
COMMENT ON COLUMN public.t_cmel_page_track.is_mobile IS '是否手机 (0:否, 1:是)';
COMMENT ON COLUMN public.t_cmel_page_track.device_model IS '设备型号';
COMMENT ON COLUMN public.t_cmel_page_track.ip IS '客户端IP';
COMMENT ON COLUMN public.t_cmel_page_track.ua IS '原始UA';
COMMENT ON COLUMN public.t_cmel_page_track.params IS '扩展参数(JSONB)';



-- 年度账单持久化字段扩展
-- DDL for t_cmel_user_data

ALTER TABLE t_cmel_user_data ADD COLUMN oa_clock_days INTEGER;
ALTER TABLE t_cmel_user_data ADD COLUMN oa_travel_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_city_count INTEGER;
ALTER TABLE t_cmel_user_data ADD COLUMN oa_area_list TEXT;
ALTER TABLE t_cmel_user_data ADD COLUMN oa_peak_month VARCHAR(8);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_peak_count VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_avg_approval_time VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_surpass_rate VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN report_random_wish TEXT;
ALTER TABLE t_cmel_user_data ADD COLUMN report_p8_keyword VARCHAR(64);
ALTER TABLE t_cmel_user_data ADD COLUMN report_p8_honor VARCHAR(255);
ALTER TABLE t_cmel_user_data ADD COLUMN report_p8_wish TEXT;
ALTER TABLE t_cmel_user_data ADD COLUMN report_full_name VARCHAR(64); -- 用户姓名(全名)
ALTER TABLE t_cmel_user_data ADD COLUMN report_name VARCHAR(32); -- 处理后的名字(2字)
ALTER TABLE t_cmel_user_data ADD COLUMN report_gender VARCHAR(8); -- 性别(男/女)
ALTER TABLE t_cmel_user_data ADD COLUMN report_role VARCHAR(32); -- 角色名称
ALTER TABLE t_cmel_user_data ADD COLUMN report_generated BOOLEAN DEFAULT FALSE;

-- getAllData OA 计算字段
ALTER TABLE t_cmel_user_data ADD COLUMN oa_entry_days INTEGER;
ALTER TABLE t_cmel_user_data ADD COLUMN oa_earliest_attendance VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_latest_attendance VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_travel_mileage DECIMAL(12,2);
ALTER TABLE t_cmel_user_data ADD COLUMN oa_process_count INTEGER;
ALTER TABLE t_cmel_user_data ADD COLUMN oa_apply_count INTEGER;
ALTER TABLE t_cmel_user_data ADD COLUMN oa_login_count INTEGER;

-- getAllData 审批计算字段
ALTER TABLE t_cmel_user_data ADD COLUMN approval_process_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_todo_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_total_project_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_total_contract_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_peak_project_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_peak_project_month VARCHAR(8);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_peak_contract_num VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_peak_contract_month VARCHAR(8);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_earliest_time VARCHAR(32);
ALTER TABLE t_cmel_user_data ADD COLUMN approval_latest_time VARCHAR(32);

-- getAllData 角色信息
ALTER TABLE t_cmel_user_data ADD COLUMN report_dept_name VARCHAR(128);
ALTER TABLE t_cmel_user_data ADD COLUMN report_post_name VARCHAR(64);

COMMENT ON COLUMN t_cmel_user_data.oa_clock_days IS '打卡天数';
COMMENT ON COLUMN t_cmel_user_data.oa_travel_num IS '出差次数';
COMMENT ON COLUMN t_cmel_user_data.oa_city_count IS '到访城市总数';
COMMENT ON COLUMN t_cmel_user_data.oa_area_list IS '城市列表 (顿号分隔)';
COMMENT ON COLUMN t_cmel_user_data.oa_peak_month IS '高光月份';
COMMENT ON COLUMN t_cmel_user_data.oa_peak_count IS '高光月份流程数';
COMMENT ON COLUMN t_cmel_user_data.oa_avg_approval_time IS '平均审批耗时';
COMMENT ON COLUMN t_cmel_user_data.oa_surpass_rate IS '超越百分比';
COMMENT ON COLUMN t_cmel_user_data.report_random_wish IS 'P7 随机抽取的年度寄语';
COMMENT ON COLUMN t_cmel_user_data.report_p8_keyword IS 'P8 年度关键词';
COMMENT ON COLUMN t_cmel_user_data.report_p8_honor IS 'P8 荣誉称号';
COMMENT ON COLUMN t_cmel_user_data.report_p8_wish IS 'P8 年度人设寄语';
COMMENT ON COLUMN t_cmel_user_data.report_full_name IS '用户姓名(全名)';
COMMENT ON COLUMN t_cmel_user_data.report_name IS '处理后的名字(2字)';
COMMENT ON COLUMN t_cmel_user_data.report_gender IS '性别(男/女)';
COMMENT ON COLUMN t_cmel_user_data.report_role IS '角色名称';
COMMENT ON COLUMN t_cmel_user_data.report_generated IS '报文是否已生成并落库';
COMMENT ON COLUMN t_cmel_user_data.oa_entry_days IS '入职天数';
COMMENT ON COLUMN t_cmel_user_data.oa_earliest_attendance IS '最早打卡时间';
COMMENT ON COLUMN t_cmel_user_data.oa_latest_attendance IS '最晚打卡时间';
COMMENT ON COLUMN t_cmel_user_data.oa_travel_mileage IS '出差总里程(公里)';
COMMENT ON COLUMN t_cmel_user_data.oa_process_count IS 'OA流程处理数';
COMMENT ON COLUMN t_cmel_user_data.oa_apply_count IS 'OA申请数';
COMMENT ON COLUMN t_cmel_user_data.approval_process_num IS '处理流程数';
COMMENT ON COLUMN t_cmel_user_data.approval_todo_num IS '待办数';
COMMENT ON COLUMN t_cmel_user_data.approval_total_project_num IS '发起项目总数';
COMMENT ON COLUMN t_cmel_user_data.approval_total_contract_num IS '发起合同总数';
COMMENT ON COLUMN t_cmel_user_data.approval_peak_project_num IS '项目最高数';
COMMENT ON COLUMN t_cmel_user_data.approval_peak_project_month IS '项目最高月份';
COMMENT ON COLUMN t_cmel_user_data.approval_peak_contract_num IS '合同最高数';
COMMENT ON COLUMN t_cmel_user_data.approval_peak_contract_month IS '合同最高月份';
COMMENT ON COLUMN t_cmel_user_data.approval_earliest_time IS '最早审批时间';
COMMENT ON COLUMN t_cmel_user_data.approval_latest_time IS '最晚审批时间';
COMMENT ON COLUMN t_cmel_user_data.report_dept_name IS '部门名称';
COMMENT ON COLUMN t_cmel_user_data.report_post_name IS '岗位名称';
COMMENT ON COLUMN t_cmel_user_data.oa_login_count IS '登录次数';


-- 年度账单缓存表 (新建)
-- DDL for t_cmel_user_report_cache
-- 整合了所有审批峰值及企微深度指标

CREATE TABLE t_cmel_user_report_cache (
    id BIGSERIAL PRIMARY KEY,
    one_id VARCHAR(64) NOT NULL UNIQUE,

    -- ========== 基础信息 ==========
    gender VARCHAR(8),                          -- 性别 (男/女)
    full_name VARCHAR(64),                      -- 姓名
    name VARCHAR(32),                           -- 处理后的名字(2字)
    dept_name VARCHAR(128),                     -- 部门名称
    post_name VARCHAR(64),                      -- 岗位名称
    role VARCHAR(32),                           -- 核心月度角色 (前台/中台/后台/信息部/经营班子)

    -- ========== 资产与概览 ==========
    entry_date DATE,                            -- 入职日期 (人事)
    entry_days INTEGER,                         -- 入职天数 (计算)
    qywx_msg_num BIGINT DEFAULT 0,              -- 企微消息总数
    qywx_chat_num INTEGER DEFAULT 0,            -- 企微沟通人数
    qywx_group_num INTEGER DEFAULT 0,           -- 企微总群数
    qywx_daily_send_num VARCHAR(64),            -- 平均每天发送企微消息数
    qywx_inner_num INTEGER DEFAULT 0,           -- 企微内部群数
    qywx_outer_num INTEGER DEFAULT 0,           -- 企微外部群数
    qywx_earliest_send_time VARCHAR(64),        -- 企微最早发送时间
    qywx_latest_send_time VARCHAR(64),          -- 企微最晚发送时间

    -- ========== 打卡时刻 ==========
    clock_days INTEGER DEFAULT 0,               -- 打卡天数
    oa_earliest_clock_time VARCHAR(32),         -- 年度最早打卡时间 (HH:mm:ss)
    oa_latest_clock_time VARCHAR(32),           -- 年度最晚打卡时间 (HH:mm:ss)

    -- ========== 足迹与忙碌 ==========
    travel_count INTEGER DEFAULT 0,             -- 年度出差总次数
    travel_mileage DECIMAL(12,2) DEFAULT 0,     -- 年度出差总里程(公里)
    travel_most_city VARCHAR(64),               -- 频率最高的城市
    travel_city_count INTEGER DEFAULT 0,        -- 年度到访城市总数
    travel_area_list TEXT,                      -- 城市列表 (顿号分隔)

    -- ========== 审批汇总 ==========
    approval_todo_num INTEGER DEFAULT 0,        -- 总待办数
    approval_process_num INTEGER DEFAULT 0,     -- 总处理流程数
    approval_total_project_num INTEGER DEFAULT 0,   -- 发起项目总数
    approval_total_contract_num INTEGER DEFAULT 0,  -- 发起合同总数
    oa_process_count INTEGER DEFAULT 0,         -- OA流程处理数
    oa_apply_count INTEGER DEFAULT 0,           -- OA申请数
    xw_approval_count INTEGER DEFAULT 0,        -- 新小微审批数
    el_approval_count INTEGER DEFAULT 0,        -- Eleasing审批数

    -- ========== 效率与高光 ==========
    oa_avg_approval_time VARCHAR(32),           -- OA平均审批时效 (小时)
    xw_avg_approval_time VARCHAR(32),           -- 新小微平均审批时效 (小时)
    el_avg_approval_time VARCHAR(32),           -- Eleasing平均审批时效 (小时)
    oa_surpass_rate VARCHAR(32),                -- 审批效率超越率
    oa_login_count INTEGER DEFAULT 0,           -- OneID系统登录次数

    -- ========== 峰值统计 ==========
    approval_peak_project_num INTEGER DEFAULT 0,   -- 项目峰值数
    approval_peak_project_month VARCHAR(32),       -- 项目峰值月份
    approval_peak_contract_num INTEGER DEFAULT 0,  -- 合同峰值数
    approval_peak_contract_month VARCHAR(32),      -- 合同峰值月份
    oa_peak_approval_month VARCHAR(32),            -- OA审批最高峰月份 (2025-XX)
    oa_peak_approval_count INTEGER DEFAULT 0,      -- OA审批最高峰月份的处理数
    xw_peak_approval_month VARCHAR(32),            -- 新小微审批最高峰月份 (2025-XX)
    xw_peak_approval_count INTEGER DEFAULT 0,      -- 新小微审批最高峰月份的处理数
    el_peak_approval_month VARCHAR(32),            -- Eleasing审批最高峰月份 (2025-XX)
    el_peak_approval_count INTEGER DEFAULT 0,      -- Eleasing审批最高峰月份的处理数
    approval_earliest_time VARCHAR(32),            -- 最早审批时刻
    approval_latest_time VARCHAR(32),              -- 最晚审批时刻

    -- ========== 信息部专属 ==========
    devops_system_count INTEGER DEFAULT 0,      -- DevOps参与系统数
    devops_iteration_count INTEGER DEFAULT 0,   -- DevOps参与迭代数
    devops_uptime VARCHAR(32),                  -- 系统运行时间/率
    devops_work_hours VARCHAR(32),              -- DevOps总工时

    -- ========== 年度人设/寄语 ==========
    random_wish TEXT,                           -- 年度寄语 (P7)
    p8_keyword VARCHAR(64),                     -- 年度关键词 (P8)
    p8_honor VARCHAR(255),                      -- 荣誉称号 (P8)
    p8_wish TEXT,                               -- 年度人设寄语 (P8)

    -- ========== 元信息 ==========
    report_generated BOOLEAN DEFAULT FALSE,     -- 是否已生成

    -- ========== 标准基础字段 ==========
    creator VARCHAR(64) DEFAULT ''::character varying NULL,    -- 创建人
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP NULL,       -- 创建时间
    updater VARCHAR(64) DEFAULT ''::character varying NULL,    -- 更新人
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP NULL,       -- 更新时间
    deleted INT2 DEFAULT 0 NULL                                 -- 逻辑删除 (0:未删除, 1:已删除)
);

CREATE INDEX idx_user_report_cache_one_id ON t_cmel_user_report_cache(one_id);

COMMENT ON TABLE t_cmel_user_report_cache IS '年度账单缓存表';
COMMENT ON COLUMN t_cmel_user_report_cache.id IS '主键ID';
COMMENT ON COLUMN t_cmel_user_report_cache.one_id IS 'OneID';
COMMENT ON COLUMN t_cmel_user_report_cache.gender IS '性别 (男/女)';
COMMENT ON COLUMN t_cmel_user_report_cache.full_name IS '用户姓名 (全名)';
COMMENT ON COLUMN t_cmel_user_report_cache.name IS '处理后的名字 (2字)';
COMMENT ON COLUMN t_cmel_user_report_cache.dept_name IS '部门名称';
COMMENT ON COLUMN t_cmel_user_report_cache.role IS '年度身份角色 (前台/中台/后台/信息部/经营班子)';
COMMENT ON COLUMN t_cmel_user_report_cache.entry_date IS '入职日期 (人事数据)';
COMMENT ON COLUMN t_cmel_user_report_cache.entry_days IS '截至当天的入职天数 (计算得到)';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_msg_num IS '年度企微消息总数';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_chat_num IS '年度企微沟通人数';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_daily_send_num IS '平均每天发送企微消息数';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_inner_num IS '企微内部群数';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_outer_num IS '企微外部群数';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_earliest_send_time IS '企微最早发送时间';
COMMENT ON COLUMN t_cmel_user_report_cache.qywx_latest_send_time IS '企微最晚发送时间';
COMMENT ON COLUMN t_cmel_user_report_cache.clock_days IS '打卡天数';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_earliest_clock_time IS '年度最早打卡时间 (格式: HH:mm:ss)';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_latest_clock_time IS '年度最晚打卡时间 (格式: HH:mm:ss)';
COMMENT ON COLUMN t_cmel_user_report_cache.travel_count IS '年度出差总次数';
COMMENT ON COLUMN t_cmel_user_report_cache.travel_mileage IS '年度出差总里程(公里)';
COMMENT ON COLUMN t_cmel_user_report_cache.travel_most_city IS '年度到访次数最多的出差城市';
COMMENT ON COLUMN t_cmel_user_report_cache.travel_city_count IS '年度到访城市总数';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_process_count IS 'OA系统年度审批数';
COMMENT ON COLUMN t_cmel_user_report_cache.xw_approval_count IS '新小微系统年度审批数';
COMMENT ON COLUMN t_cmel_user_report_cache.el_approval_count IS 'Eleasing系统年度审批数';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_avg_approval_time IS 'OA平均审批时效 (小时)';
COMMENT ON COLUMN t_cmel_user_report_cache.xw_avg_approval_time IS '新小微平均审批时效 (小时)';
COMMENT ON COLUMN t_cmel_user_report_cache.el_avg_approval_time IS 'Eleasing平均审批时效 (小时)';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_login_count IS '年度OneID系统登录次数';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_peak_approval_month IS 'OA审批最高峰月份 (格式: 2025-XX)';
COMMENT ON COLUMN t_cmel_user_report_cache.oa_peak_approval_count IS 'OA审批最高峰月份的处理数';
COMMENT ON COLUMN t_cmel_user_report_cache.xw_peak_approval_month IS '新小微审批最高峰月份 (格式: 2025-XX)';
COMMENT ON COLUMN t_cmel_user_report_cache.xw_peak_approval_count IS '新小微审批最高峰月份的处理数';
COMMENT ON COLUMN t_cmel_user_report_cache.el_peak_approval_month IS 'Eleasing审批最高峰月份 (格式: 2025-XX)';
COMMENT ON COLUMN t_cmel_user_report_cache.el_peak_approval_count IS 'Eleasing审批最高峰月份的处理数';
COMMENT ON COLUMN t_cmel_user_report_cache.devops_system_count IS 'DevOps参与系统数 (信息部专属)';
COMMENT ON COLUMN t_cmel_user_report_cache.devops_iteration_count IS 'DevOps参与迭代数 (信息部专属)';
COMMENT ON COLUMN t_cmel_user_report_cache.devops_uptime IS 'DevOps系统正常运行时间/率 (信息部专属)';
COMMENT ON COLUMN t_cmel_user_report_cache.devops_work_hours IS 'DevOps投入总工时 (信息部专属)';
COMMENT ON COLUMN t_cmel_user_report_cache.random_wish IS 'P7 随机生成的年度寄语';
COMMENT ON COLUMN t_cmel_user_report_cache.p8_keyword IS 'P8 年度关键词';
COMMENT ON COLUMN t_cmel_user_report_cache.p8_honor IS 'P8 年度荣誉称号';
COMMENT ON COLUMN t_cmel_user_report_cache.p8_wish IS 'P8 年度人设寄语';
COMMENT ON COLUMN t_cmel_user_report_cache.report_generated IS '数据是否已计算生成标志 (0:未生成, 1:已生成)';
COMMENT ON COLUMN t_cmel_user_report_cache.creator IS '创建者';
COMMENT ON COLUMN t_cmel_user_report_cache.create_time IS '创建时间';
COMMENT ON COLUMN t_cmel_user_report_cache.updater IS '更新者';
COMMENT ON COLUMN t_cmel_user_report_cache.update_time IS '更新时间';
COMMENT ON COLUMN t_cmel_user_report_cache.deleted IS '逻辑删除 (0:未删除, 1:已删除)';


-- 1. 为年度账单缓存表增加邮件统计字段
ALTER TABLE t_cmel_user_report_cache ADD COLUMN IF NOT EXISTS email_count INTEGER DEFAULT 0;
ALTER TABLE t_cmel_user_report_cache ADD COLUMN IF NOT EXISTS latest_email_time VARCHAR(32);

COMMENT ON COLUMN t_cmel_user_report_cache.email_count IS '年度发送邮件总数';
COMMENT ON COLUMN t_cmel_user_report_cache.latest_email_time IS '年度最晚发送邮件时间 (格式: HH:mm:ss)';


-- 领导报表文案表 (针对于领导的固定文案存储)
CREATE SEQUENCE IF NOT EXISTS t_cmel_leader_report_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE IF NOT EXISTS t_cmel_leader_report (
    id BIGINT PRIMARY KEY DEFAULT nextval('t_cmel_leader_report_id_seq'),
    one_id VARCHAR(255) NOT NULL,
    name VARCHAR(255),
    p1 TEXT,
    p2 TEXT,
    p3 TEXT,
    p4 TEXT,
    p5 TEXT,
    p6 TEXT,
    p7 TEXT,
    p8 TEXT,

    -- 基础审计字段 (参考 BaseDO)
    creator VARCHAR(64) DEFAULT '',
    create_time TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64) DEFAULT '',
    update_time TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    tenant_id BIGINT DEFAULT 0
);

COMMENT ON TABLE t_cmel_leader_report IS '领导报表文案表';
COMMENT ON COLUMN t_cmel_leader_report.id IS '主键';
COMMENT ON COLUMN t_cmel_leader_report.one_id IS '用户唯一OneID';
COMMENT ON COLUMN t_cmel_leader_report.name IS '姓名';
COMMENT ON COLUMN t_cmel_leader_report.p1 IS 'P1固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p2 IS 'P2固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p3 IS 'P3固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p4 IS 'P4固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p5 IS 'P5固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p6 IS 'P6固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p7 IS 'P7固定文案';
COMMENT ON COLUMN t_cmel_leader_report.p8 IS 'P8固定文案';

CREATE INDEX idx_leader_report_one_id ON t_cmel_leader_report(one_id);


ALTER TABLE public.t_cmel_leader_report ALTER COLUMN deleted TYPE int2 USING deleted::int2;
ALTER TABLE public.t_cmel_leader_report ALTER COLUMN deleted SET DEFAULT 0;

