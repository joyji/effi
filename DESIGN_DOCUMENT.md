# cm-effi-layer 研发效能度量与协同平台 - 详细设计文档

> 本文档面向新手开发者，详细介绍项目的各个方面，帮助你快速理解和上手项目。

---

## 目录

1. [项目概述](#1-项目概述)
2. [技术架构](#2-技术架构)
3. [模块详解](#3-模块详解)
4. [核心业务功能](#4-核心业务功能)
5. [数据库设计](#5-数据库设计)
6. [API接口设计](#6-api接口设计)
7. [第三方系统集成](#7-第三方系统集成)
8. [定时任务](#8-定时任务)
9. [配置说明](#9-配置说明)
10. [开发指南](#10-开发指南)
11. [部署指南](#11-部署指南)

---

## 1. 项目概述

### 1.1 项目背景

`cm-effi-layer` 是一个**研发效能度量与协同平台**，旨在帮助企业实现：
- 需求全生命周期管理
- 项目效能可视化分析
- 多系统数据集成与同步
- 团队协作效率提升

### 1.2 项目定位

本项目是一个**后端服务层**（Layer），作为企业内部多个业务系统的数据聚合和展示层，负责：
- 从各个业务系统采集数据
- 进行数据清洗、转换和统计
- 提供统一的API接口给前端展示

### 1.3 核心价值

```
┌─────────────────────────────────────────────────────────────────┐
│                        cm-effi-layer 平台                        │
├─────────────────────────────────────────────────────────────────┤
│  ✅ 需求管理    →  从提出到上线的全流程追踪                        │
│  ✅ 效能看板    →  项目进度、需求状态的实时可视化                   │
│  ✅ 数据集成    →  打通OA、钉钉、企微、DevOps等多个系统              │
│  ✅ 自动化统计  →  定时同步数据，自动生成报表                       │
└─────────────────────────────────────────────────────────────────┘
```

---

## 2. 技术架构

### 2.1 技术栈总览

| 类别 | 技术 | 版本 | 说明 |
|------|------|------|------|
| **开发语言** | Java | 17 | LTS版本，支持现代Java特性 |
| **核心框架** | Spring Boot | 3.4.1 | 主流微服务框架 |
| **微服务** | Spring Cloud | 2023.x | 服务注册、配置中心 |
| **注册/配置中心** | Nacos | - | 阿里巴巴开源的服务治理平台 |
| **ORM框架** | MyBatis-Plus | - | 增强版MyBatis，简化数据库操作 |
| **数据库** | PostgreSQL | - | 主数据库（支持JSON类型） |
| **缓存** | Redis + Redisson | - | 分布式缓存和锁 |
| **RPC调用** | OpenFeign | - | 声明式HTTP客户端 |
| **定时任务** | XXL-Job | - | 分布式任务调度 |
| **API文档** | Swagger/OpenAPI | 3.0 | 接口文档自动生成 |
| **工具库** | Lombok | 1.18.36 | 简化POJO代码 |
| **对象映射** | MapStruct | 1.6.3 | DTO/VO/DO对象转换 |
| **钉钉集成** | DingTalk SDK | 2.0.0 | 钉钉开放平台SDK |

### 2.2 项目结构图

```
cm-effi-layer/                          # 项目根目录
├── cm-effi-layer-client/               # 【客户端层】外部服务调用
│   └── src/main/java/.../client/
│       ├── bus/                        # 业务系统客户端（用户同步）
│       ├── devops/                     # DevOps系统客户端
│       ├── dingding/                   # 钉钉/OA系统客户端
│       ├── infra/                      # 基础设施服务客户端
│       ├── itsm/                       # ITSM工单系统客户端
│       ├── metric/                     # 指标系统客户端
│       ├── system/                     # 系统服务客户端
│       ├── third/                      # 第三方服务客户端
│       └── wecom/                      # 企业微信客户端
│
├── cm-effi-layer-common/               # 【公共层】通用组件
│   └── src/main/java/.../common/
│       ├── config/                     # 配置类（线程池等）
│       ├── constants/                  # 常量定义
│       ├── dto/                        # 数据传输对象（DTO）
│       ├── enums/                      # 枚举定义
│       ├── utils/                      # 工具类
│       └── vo/                         # 视图对象（VO）
│
├── cm-effi-layer-controller/           # 【控制层】API接口
│   └── src/main/java/.../controller/
│       ├── admin/                      # 管理端接口
│       └── app/                        # 应用端接口
│           ├── heima/                  # 黑马相关接口
│           ├── metric/                 # 指标相关接口
│           ├── statistics/             # 统计相关接口
│           └── wecom/                  # 企微相关接口
│
├── cm-effi-layer-dal/                  # 【数据访问层】数据库操作
│   └── src/main/java/.../dal/
│       ├── config/                     # 数据源配置
│       ├── entity/                     # 数据库实体（DO）
│       │   ├── rosino/                 # 核心业务实体
│       │   └── fangyun/                # 房云业务实体
│       └── mapper/                     # MyBatis Mapper接口
│
├── cm-effi-layer-facade/               # 【门面层】对外服务接口
│
├── cm-effi-layer-job/                  # 【任务层】定时任务
│   └── src/main/java/.../job/
│       ├── dept/                       # 部门同步任务
│       ├── itsm/                       # ITSM数据同步任务
│       ├── rules/                      # 规则处理任务
│       └── user/                       # 用户同步任务
│
├── cm-effi-layer-runner/               # 【启动层】应用启动入口
│   └── src/main/
│       ├── java/.../LayerServerApplication.java  # 启动类
│       └── resources/
│           ├── application.yaml        # 主配置文件
│           ├── application-local.yaml  # 本地环境配置
│           ├── application-dev.yaml    # 开发环境配置
│           ├── application-prod.yaml   # 生产环境配置
│           └── logback-spring.xml      # 日志配置
│
├── cm-effi-layer-service/              # 【服务层】业务逻辑
│   └── src/main/java/.../service/
│       ├── impl/                       # 服务实现
│       ├── dashboard/                  # 仪表盘服务
│       ├── heima/                      # 黑马相关服务
│       ├── itsm/                       # ITSM相关服务
│       ├── pmo/                        # PMO统计服务
│       ├── security/                   # 安全服务
│       └── user/                       # 用户服务
│
├── script/                             # 数据库脚本
│   └── init.sql                        # 初始化SQL
│
└── pom.xml                             # Maven父POM
```

### 2.3 分层架构图

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              前端应用层                                      │
│                    (Vue.js / React 等Web应用)                                │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                           cm-effi-layer-controller                          │
│                              【控制层 Controller】                           │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐             │
│  │ RequirementData │  │   EnumDict      │  │   Heima...      │             │
│  │ BoardController │  │   Controller    │  │   Controller    │             │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘             │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                                    ▼
┌─────────────────────────────────────────────────────────────────────────────┐
│                            cm-effi-layer-service                            │
│                               【服务层 Service】                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐             │
│  │ EpicRequirement │  │ CalendarBoard   │  │   Project       │             │
│  │    Service      │  │    Service      │  │   Service       │             │
│  └─────────────────┘  └─────────────────┘  └─────────────────┘             │
└─────────────────────────────────────────────────────────────────────────────┘
                                    │
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
┌───────────────────────┐  ┌───────────────┐  ┌───────────────────────┐
│   cm-effi-layer-dal   │  │cm-effi-layer  │  │   cm-effi-layer-job   │
│   【数据访问层 DAL】   │  │    -client    │  │   【定时任务层 Job】   │
│  ┌─────────────────┐  │  │【外部调用层】 │  │  ┌─────────────────┐  │
│  │  Entity (DO)    │  │  │               │  │  │  UserSyncJob    │  │
│  │  Mapper         │  │  │ Feign Client  │  │  │  DeptSyncJob    │  │
│  └─────────────────┘  │  │               │  │  └─────────────────┘  │
└───────────────────────┘  └───────────────┘  └───────────────────────┘
         │                        │                       │
         ▼                        ▼                       ▼
┌─────────────────┐    ┌─────────────────────┐    ┌─────────────────┐
│   PostgreSQL    │    │ 外部系统 (OA/钉钉/   │    │    XXL-Job      │
│    数据库       │    │  企微/DevOps/ITSM)  │    │   任务调度中心   │
└─────────────────┘    └─────────────────────┘    └─────────────────┘
```

---

## 3. 模块详解

### 3.1 cm-effi-layer-runner（启动层）

**职责**：项目的启动入口，整合所有模块。

**核心文件**：
- `LayerServerApplication.java` - Spring Boot启动类

```java
@SpringBootApplication
@EnableFeignClients(basePackages = {
    "com.rosino.biz.mit.system.facade",   // 系统服务
    "com.rosino.biz.mit.wecom.facade",    // 企微服务
    "com.rosino.biz.mit.infra.facade",    // 基础设施服务
    "com.rosino.biz.mit.bus.facade",      // 业务服务
    "com.spholdingfl.base.interf.facade"  // 基础接口
})
public class LayerServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(LayerServerApplication.class, args);
    }
}
```

**配置文件说明**：

| 配置文件 | 用途 | 激活方式 |
|---------|------|---------|
| `application.yaml` | 主配置，定义通用配置 | 默认加载 |
| `application-local.yaml` | 本地开发环境 | `spring.profiles.active=local` |
| `application-dev.yaml` | 开发环境 | `spring.profiles.active=dev` |
| `application-stg1.yaml` | 测试环境1 | `spring.profiles.active=stg1` |
| `application-stg3.yaml` | 测试环境3 | `spring.profiles.active=stg3` |
| `application-prod.yaml` | 生产环境 | `spring.profiles.active=prod` |

### 3.2 cm-effi-layer-common（公共层）

**职责**：提供通用的DTO、VO、枚举、工具类等。

#### 3.2.1 DTO（数据传输对象）

用于不同层之间传输数据，或接收前端请求参数。

| DTO类 | 用途 | 主要字段 |
|-------|------|---------|
| `EpicRequirementDTO` | 史诗需求详情 | title, proposer, status, expectedLaunchTime等 |
| `CalendarBoardDTO` | 日历看板查询参数 | boardId, startDate, endDate |
| `DetailBoardDTO` | 详情看板查询参数 | projectLevel, status, involvedSystem |
| `BoardProjectConfigDTO` | 看板项目配置 | boardId, projectId, config |
| `ProjectDTO` | 项目查询参数 | projectLevel, projectStatus |

#### 3.2.2 VO（视图对象）

用于返回给前端展示的数据。

| VO类 | 用途 | 主要字段 |
|------|------|---------|
| `CalendarBoardVO` | 日历看板展示 | boardName, displayOrder, status |
| `RequirementStatsGroupVO` | 需求状态统计分组 | groupName, statusList, count |
| `ProjectLevelCountVO` | 项目分级统计 | projectLevel, count |
| `RequirementProjectDetailVO` | 需求项目详情 | projectName, dataList |

#### 3.2.3 枚举类

定义业务中的固定值，提高代码可读性。

**项目状态枚举** (`ProjectStatusEnum`)：
```java
public enum ProjectStatusEnum {
    START("START", "开始"),      // 项目启动
    PAUSE("PAUSE", "暂停"),      // 项目暂停
    CLOSE("CLOSE", "关闭");      // 项目关闭
}
```

**需求状态枚举** (`RequirementStatusEnum`)：
```java
public enum RequirementStatusEnum {
    EVALUATING("EVALUATING", "待评估", 1),
    IN_POOL("IN_POOL", "需求入池", 2),
    ANALYZING("ANALYZING", "需求分析", 3),
    TO_BE_CONFIRMED("TO_BE_CONFIRMED", "需求待确认", 4),
    CONFIRMED("CONFIRMED", "需求已确认", 5),
    DEVELOPMENT("DEVELOPMENT", "需求研发", 6),
    TO_BE_PRODUCT_ACCEPTANCE("TO_BE_PRODUCT_ACCEPTANCE", "待产品验收", 7),
    TO_BE_USER_ACCEPTANCE("TO_BE_USER_ACCEPTANCE", "待用户验收", 8),
    USER_ACCEPTED("USER_ACCEPTED", "用户已验收", 9),
    IN_PRODUCTION("IN_PRODUCTION", "需求投产", 10),
    ONLINE("ONLINE", "已上线", 11),
    SUSPENDED("SUSPENDED", "需求挂起", 12),
    REJECTED("REJECTED", "需求拒绝", 13),
    CANCELLED("CANCELLED", "需求取消", 14);
}
```

**项目分级枚举** (`ProjectLevelEnum`)：
- 公司重点
- 部门重点
- 一般项目
- 常规迭代

### 3.3 cm-effi-layer-dal（数据访问层）

**职责**：数据库实体定义和Mapper接口。

#### 3.3.1 实体类（Entity/DO）

实体类对应数据库表，使用MyBatis-Plus注解。

**项目实体** (`ProjectDO`)：
```java
@Getter @Setter
@TableName("t_cmel_project")
public class ProjectDO extends BaseDO {
    @TableId
    private Long id;
    
    @TableField("project_code")
    private String projectCode;       // 项目编码
    
    @TableField("project_name")
    private String projectName;       // 项目名称
    
    @TableField("owner")
    private String owner;             // 项目负责人
    
    @TableField("project_level")
    private String projectLevel;      // 项目分级
    
    @TableField("start_date")
    private LocalDate startDate;      // 开始日期
    
    @TableField("end_date")
    private LocalDate endDate;        // 结束日期
    
    @TableField("project_status")
    private String projectStatus;     // 项目状态
    
    @TableField("project_type")
    private String projectType;       // 项目类型
    
    @TableField("member_count")
    private String memberCount;       // 成员数量
    
    @TableField("related_department")
    private String relatedDepartment; // 关联部门
}
```

**日历看板实体** (`CalendarBoardDO`)：
```java
@Getter @Setter
@TableName("t_cmel_calendar_board")
public class CalendarBoardDO extends BaseDO {
    @TableId
    private Long id;
    
    @TableField("board_name")
    private String boardName;         // 看板名称
    
    @TableField("display_order")
    private Integer displayOrder;     // 显示顺序
    
    @TableField("revision_date")
    private LocalDateTime revisionDate; // 修订日期
    
    @TableField("status")
    private Short status;             // 状态
    
    @TableField("remark")
    private String remark;            // 备注
}
```

#### 3.3.2 数据库表清单

| 表名 | 说明 | 所属模块 |
|------|------|---------|
| `t_cmel_project` | 项目信息表 | 核心业务 |
| `t_cmel_calendar_board` | 日历看板表 | 核心业务 |
| `t_cmel_board_project` | 看板项目关联表 | 核心业务 |
| `t_cmel_iteration` | 迭代表 | 核心业务 |
| `t_cmel_enum_dict` | 枚举字典表 | 核心业务 |
| `t_cmel_param_config` | 参数配置表 | 核心业务 |
| `t_cmel_thank_you` | 感谢留言表 | 团队协作 |
| `t_cmel_page_track` | 页面埋点记录表 | 数据统计 |
| `t_cmel_user_data` | 用户数据表 | 年度账单 |
| `t_cmel_user_report_cache` | 年度账单缓存表 | 年度账单 |
| `t_cmel_leader_report` | 领导报表文案表 | 年度账单 |

### 3.4 cm-effi-layer-service（服务层）

**职责**：实现核心业务逻辑。

#### 3.4.1 核心服务接口

| 服务接口 | 职责 | 主要方法 |
|---------|------|---------|
| `EpicRequirementService` | 史诗需求管理 | queryRequirementStats, queryCalendarBoardEpic |
| `CalendarBoardService` | 日历看板管理 | boardProjectConfigList, updateBoardProjectConfig |
| `ProjectService` | 项目管理 | queryProjectLevelCount, querySystemProjectList |
| `IterationService` | 迭代管理 | 迭代相关操作 |
| `EnumDictService` | 枚举字典 | 字典数据查询 |

#### 3.4.2 服务实现示例

`EpicRequirementService` 接口定义：
```java
public interface EpicRequirementService {
    // 需求状态统计分析查询
    List<RequirementStatsGroupVO> queryRequirementStats();
    
    // 需求详情看板查询
    List<RequirementProjectDetailVO> queryRequirementDetail(DetailBoardDTO dto);
    
    // 需求详情列表查询（分页）
    IPage<EpicRequirementDTO> queryRequirementDetailList(IPage<EpicRequirementDTO> page, DetailBoardDTO dto);
    
    // 需求日历看板查询
    List<CalendarBoardVO> queryCalendarBoardEpic();
    
    // 需求日历看板按日期查询
    List<CalendarBoardEpicVO> queryCalendarBoardEpicByDate(CalendarBoardDTO dto);
    
    // 需求时点列表查询
    List<EpicRequirementPointDTO> queryRequirementPointList(DetailBoardDTO dto);
}
```

### 3.5 cm-effi-layer-controller（控制层）

**职责**：定义REST API接口，接收前端请求。

#### 3.5.1 核心控制器

| 控制器 | 路径前缀 | 职责 |
|--------|---------|------|
| `RequirementDataBoardController` | `/requirementDataBoard` | 需求数据看板 |
| `EnumDictController` | `/enumDict` | 枚举字典 |
| `HeimaController` | `/heima` | 黑马相关 |
| `WecomController` | `/wecom` | 企微相关 |

#### 3.5.2 API接口示例

`RequirementDataBoardController` 接口清单：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/queryProjectLevelCount` | 项目分级分布查询 |
| POST | `/querySystemProjectList` | 系统/项目清单查询 |
| GET | `/queryRequirementStats` | 需求状态统计分析 |
| POST | `/queryRequirementDetail` | 需求详情看板查询 |
| POST | `/queryRequirementDetailList` | 需求详情列表查询（分页） |
| GET | `/queryCalendarBoardEpic` | 需求日历看板查询 |
| POST | `/queryCalendarBoardEpicByDate` | 需求日历按日期查询 |
| POST | `/exportRequirementDetail` | 需求看板导出Excel |
| GET | `/configProjectList` | 项目复选框数据 |
| GET | `/configInvolvedSystemList` | 涉及系统复选框数据 |

### 3.6 cm-effi-layer-client（客户端层）

**职责**：封装对外部系统的调用，使用Feign实现RPC。

#### 3.6.1 外部系统客户端

| 客户端 | 目标系统 | 主要功能 |
|--------|---------|---------|
| `BusUserClientService` | 业务系统 | 用户数据同步 |
| `BusOrgClientService` | 业务系统 | 组织架构同步 |
| `ItsmClientService` | ITSM | 工单查询 |
| `OaClientService` | 钉钉/OA | OA流程数据 |
| `WecomMsgClientService` | 企业微信 | 消息推送 |
| `DevOpsClientService` | DevOps | 研发数据 |
| `MetricClientService` | 指标系统 | 指标数据 |
| `InfraHolidayClientService` | 基础设施 | 节假日查询 |

### 3.7 cm-effi-layer-job（定时任务层）

**职责**：执行定时数据同步任务。

#### 3.7.1 定时任务清单

| 任务类 | 任务名称 | 功能说明 |
|--------|---------|---------|
| `UserSyncJob` | userSyncJob | 用户数据同步 |
| `DeptSyncJob` | deptSyncJob | 部门数据同步 |
| `ItsmSyncJob` | itsmSyncJob | ITSM工单同步 |

#### 3.7.2 任务实现示例

```java
@Slf4j
@Component
public class UserSyncJob {
    @Autowired
    private UserService userService;

    @XxlJob("userSyncJob")
    public void execute() throws Exception {
        XxlJobHelper.log(">>>>>开始同步用户数据<<<<<");
        try {
            userService.syncUserInfo();
            XxlJobHelper.handleSuccess();
        } catch (Exception e) {
            log.error("用户同步异常：{}", e);
            XxlJobHelper.handleFail(e.getMessage());
        }
    }
}
```

---

## 4. 核心业务功能

### 4.1 功能树概览

```
研发效能度量与协同平台
├── 需求与项目管理
│   ├── 日历看板管理
│   │   ├── 看板项目关联
│   │   ├── 看板日期配置
│   │   └── 看板史诗查询
│   ├── 史诗需求管理
│   │   ├── 需求状态统计
│   │   ├── 需求详情查询
│   │   └── 需求时点分析
│   ├── 特性需求管理
│   └── 迭代与项目配置
│
├── 效能看板与统计
│   ├── 部门效能统计
│   ├── 史诗进度分析
│   ├── 需求层级计数
│   ├── 月度概览报表
│   └── 看板数据导出
│
├── 第三方系统集成
│   ├── ITSM工单集成
│   ├── 钉钉/OA对接
│   ├── 企微消息服务
│   ├── DevOps系统对接
│   └── 基础设施对接
│
└── 数据采集与治理
    ├── 多源数据导入
    │   ├── OA流程数据
    │   ├── DevOps指标数据
    │   ├── CRM/租赁系统数据
    │   └── 企微会话/打卡数据
    ├── 页面埋点跟踪
    ├── 感谢激励管理
    └── 考勤与组织同步
```

### 4.2 需求管理流程

```
┌──────────────────────────────────────────────────────────────────────────────┐
│                           需求生命周期流程                                    │
├──────────────────────────────────────────────────────────────────────────────┤
│                                                                              │
│  ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐   │
│  │ 待评估  │───▶│需求入池 │───▶│需求分析 │───▶│需求待确认│───▶│需求已确认│   │
│  │EVALUATING│   │IN_POOL │   │ANALYZING│   │TO_BE_   │   │CONFIRMED │   │
│  │         │   │         │   │         │   │CONFIRMED│   │         │   │
│  └─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘   │
│                                                      │                      │
│                                                      ▼                      │
│  ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐   │
│  │ 已上线  │◀───│需求投产 │◀───│用户已验收│◀───│待用户验收│◀───│需求研发 │   │
│  │ ONLINE  │   │IN_      │   │USER_    │   │TO_BE_   │   │DEVELOP- │   │
│  │         │   │PRODUCTION│   │ACCEPTED │   │USER_    │   │MENT     │   │
│  └─────────┘    └─────────┘    └─────────┘    │ACCEPTANCE│   └─────────┘   │
│                                ▲              └─────────┘    ▲              │
│                                │                             │              │
│                                │    ┌─────────┐             │              │
│                                └────│待产品验收│─────────────┘              │
│                                     │TO_BE_   │                            │
│                                     │PRODUCT_ │                            │
│                                     │ACCEPTANCE│                           │
│                                     └─────────┘                            │
│                                                                              │
│  特殊状态：需求挂起(SUSPENDED)、需求拒绝(REJECTED)、需求取消(CANCELLED)      │
└──────────────────────────────────────────────────────────────────────────────┘
```

### 4.3 项目分级体系

| 分级 | 说明 | 特点 |
|------|------|------|
| 公司重点 | 公司级战略项目 | 资源优先，高层关注 |
| 部门重点 | 部门级核心项目 | 部门资源倾斜 |
| 一般项目 | 常规业务项目 | 正常推进 |
| 常规迭代 | 日常迭代优化 | 小步快跑 |

---

## 5. 数据库设计

### 5.1 数据库选型

使用 **PostgreSQL**，原因：
- 支持JSON/JSONB类型，方便存储扩展数据
- 强大的索引能力
- 开源免费，性能稳定

### 5.2 核心表设计

#### 5.2.1 项目信息表 (t_cmel_project)

```sql
CREATE TABLE t_cmel_project (
    id BIGSERIAL PRIMARY KEY,
    project_code VARCHAR(64),           -- 项目编码
    project_name VARCHAR(255),          -- 项目名称
    owner VARCHAR(64),                  -- 项目负责人
    owner_id VARCHAR(64),               -- 负责人ID
    project_level VARCHAR(32),          -- 项目分级
    start_date DATE,                    -- 开始日期
    end_date DATE,                      -- 结束日期
    project_status VARCHAR(32),         -- 项目状态
    project_type VARCHAR(32),           -- 项目类型
    member_count VARCHAR(32),           -- 成员数量
    repository_count VARCHAR(32),       -- 仓库数量
    related_department VARCHAR(255),    -- 关联部门
    
    -- 审计字段
    creator VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT2 DEFAULT 0
);
```

#### 5.2.2 日历看板表 (t_cmel_calendar_board)

```sql
CREATE TABLE t_cmel_calendar_board (
    id BIGSERIAL PRIMARY KEY,
    board_name VARCHAR(128),            -- 看板名称
    display_order INT4,                 -- 显示顺序
    revision_date TIMESTAMP,            -- 修订日期
    status INT2,                        -- 状态
    remark VARCHAR(500),                -- 备注
    
    -- 审计字段
    creator VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT2 DEFAULT 0
);
```

#### 5.2.3 感谢留言表 (t_cmel_thank_you)

```sql
CREATE TABLE t_cmel_thank_you (
    id BIGSERIAL PRIMARY KEY,
    sender_one_id VARCHAR(64) NOT NULL,     -- 发送人OneID
    sender_name VARCHAR(64) NOT NULL,       -- 发送人姓名
    receiver_one_id VARCHAR(64) NOT NULL,   -- 接收人OneID
    receiver_name VARCHAR(64) NOT NULL,     -- 接收人姓名
    content TEXT,                           -- 感谢内容
    tags VARCHAR(500),                      -- 标签列表(JSON)
    
    -- 审计字段
    creator VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT2 DEFAULT 0
);
```

#### 5.2.4 页面埋点记录表 (t_cmel_page_track)

```sql
CREATE TABLE t_cmel_page_track (
    id BIGSERIAL PRIMARY KEY,
    one_id VARCHAR(64) NOT NULL,            -- 用户OneID
    user_name VARCHAR(64),                  -- 用户姓名
    page_name VARCHAR(128) NOT NULL,        -- 页面名称
    page_url VARCHAR(255) NOT NULL,         -- 页面路径
    
    -- 设备与环境信息
    os_name VARCHAR(64),                    -- 操作系统
    browser_name VARCHAR(64),               -- 浏览器
    browser_version VARCHAR(64),            -- 浏览器版本
    is_mobile INT2,                         -- 是否手机
    device_model VARCHAR(128),              -- 设备型号
    ip VARCHAR(64),                         -- 客户端IP
    ua TEXT,                                -- 原始User-Agent
    params JSONB,                           -- 扩展参数
    
    -- 审计字段
    creator VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updater VARCHAR(64),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT2 DEFAULT 0
);
```

### 5.3 索引设计

```sql
-- 感谢留言表索引
CREATE INDEX idx_thank_sender ON t_cmel_thank_you(sender_one_id);
CREATE INDEX idx_thank_receiver ON t_cmel_thank_you(receiver_one_id);

-- 页面埋点表索引
CREATE INDEX idx_page_track_one_id ON t_cmel_page_track(one_id);
CREATE INDEX idx_page_track_url ON t_cmel_page_track(page_url);

-- 年度账单缓存表索引
CREATE INDEX idx_user_report_cache_one_id ON t_cmel_user_report_cache(one_id);

-- 领导报表索引
CREATE INDEX idx_leader_report_one_id ON t_cmel_leader_report(one_id);
```

---

## 6. API接口设计

### 6.1 接口规范

#### 6.1.1 统一响应格式

所有接口返回统一的JSON格式：

```json
{
    "code": 0,           // 状态码：0表示成功，非0表示失败
    "msg": "success",    // 提示信息
    "data": {}           // 业务数据
}
```

#### 6.1.2 分页请求格式

```
GET /api/list?current=1&size=10

请求参数：
- current: 当前页码，从1开始
- size: 每页条数，默认10

响应格式：
{
    "code": 0,
    "msg": "success",
    "data": {
        "records": [],      // 数据列表
        "total": 100,       // 总记录数
        "size": 10,         // 每页条数
        "current": 1,       // 当前页
        "pages": 10         // 总页数
    }
}
```

### 6.2 核心接口详解

#### 6.2.1 需求状态统计分析

**接口**：`GET /requirementDataBoard/queryRequirementStats`

**说明**：查询各状态的需求数量统计

**响应示例**：
```json
{
    "code": 0,
    "msg": "success",
    "data": [
        {
            "groupName": "待评估",
            "statusList": ["待评估", "需求挂起"],
            "count": 15
        },
        {
            "groupName": "需求分析",
            "statusList": ["需求分析", "需求待确认", "需求已确认"],
            "count": 23
        },
        {
            "groupName": "需求研发",
            "statusList": ["需求研发", "待产品验收"],
            "count": 18
        }
    ]
}
```

#### 6.2.2 需求详情看板查询

**接口**：`POST /requirementDataBoard/queryRequirementDetail`

**请求体**：
```json
{
    "projectLevel": "公司重点",
    "status": "需求研发",
    "involvedSystem": "CRM系统",
    "startDate": "2025-01-01",
    "endDate": "2025-12-31"
}
```

**响应示例**：
```json
{
    "code": 0,
    "msg": "success",
    "data": [
        {
            "projectName": "CRM升级项目",
            "projectLevel": "公司重点",
            "dataList": [
                {
                    "title": "客户管理模块优化",
                    "proposer": "张三",
                    "proposerDepartment": "销售部",
                    "status": "需求研发",
                    "expectedLaunchTime": "2025-06-30",
                    "productManager": "李四"
                }
            ]
        }
    ]
}
```

#### 6.2.3 需求看板导出

**接口**：`POST /requirementDataBoard/exportRequirementDetail`

**说明**：导出需求看板数据为Excel文件

**请求体**：同需求详情查询

**响应**：Excel文件下载

---

## 7. 第三方系统集成

### 7.1 系统集成架构

```
                    ┌─────────────────────────────────────┐
                    │          cm-effi-layer              │
                    │        (数据聚合展示层)              │
                    └─────────────────────────────────────┘
                                    │
        ┌───────────┬───────────┬───┴───┬───────────┬───────────┐
        ▼           ▼           ▼       ▼           ▼           ▼
   ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐
   │  OA/    │ │  钉钉   │ │ 企业微信 │ │ DevOps  │ │  ITSM   │ │  指标   │
   │  审批   │ │         │ │         │ │         │ │         │ │  系统   │
   └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘
        │           │           │           │           │           │
        ▼           ▼           ▼           ▼           ▼           ▼
   审批流程     考勤打卡     消息通知     代码仓库    工单管理    效能指标
   合同管理     组织架构     会话存档     迭代管理    问题跟踪    度量数据
```

### 7.2 各系统集成内容

| 系统 | 集成方式 | 数据内容 | 用途 |
|------|---------|---------|------|
| **OA系统** | API调用 | 审批流程、合同、项目审批 | 年度账单统计 |
| **钉钉** | DingTalk SDK | 考勤、组织架构、打卡 | 组织同步、考勤统计 |
| **企业微信** | Feign调用 | 消息推送、会话存档 | 消息通知、沟通统计 |
| **DevOps** | Feign调用 | 代码仓库、迭代、工时 | 研发效能统计 |
| **ITSM** | REST API | 工单、问题 | 运维数据统计 |
| **指标系统** | Feign调用 | 效能指标 | 度量数据展示 |

### 7.3 Feign客户端示例

```java
// ITSM工单客户端
public interface ItsmClientService {
    // 获取工单列表
    ItsmRequestsResp requests(Map<String, String> params);
    
    // 获取工单详情
    String requestDetail(Map<String, String> params, String requestId);
    
    // 获取工单历史
    String requestHistory(Map<String, String> params, String requestId);
    
    // 获取工单工时
    String requestWorklogs(Map<String, String> params, String requestId);
}

// 业务系统用户客户端
public interface BusUserClientService {
    // 获取所有用户列表
    List<OneIDUserRespVO> getAllUserList();
}
```

---

## 8. 定时任务

### 8.1 任务调度架构

```
┌─────────────────────────────────────────────────────────────────┐
│                      XXL-Job 调度中心                            │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  任务管理  │  执行日志  │  路由策略  │  失败重试  │  告警  │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              │
                              │ HTTP 调度
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                     cm-effi-layer-job                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │UserSyncJob  │  │DeptSyncJob  │  │ItsmSyncJob  │  ...        │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
                    ┌─────────────────┐
                    │   数据库/外部API │
                    └─────────────────┘
```

### 8.2 任务配置

在XXL-Job调度中心配置任务：

| 任务名称 | Cron表达式 | 执行器 | 路由策略 |
|---------|-----------|--------|---------|
| userSyncJob | `0 0 2 * * ?` | cm-effi-layer | 第一个 |
| deptSyncJob | `0 0 3 * * ?` | cm-effi-layer | 第一个 |
| itsmSyncJob | `0 30 * * * ?` | cm-effi-layer | 轮询 |

### 8.3 任务开发规范

```java
@Slf4j
@Component
public class UserSyncJob {
    
    @Autowired
    private UserService userService;

    @XxlJob("userSyncJob")
    public void execute() throws Exception {
        // 1. 记录开始日志
        XxlJobHelper.log(">>>>>开始同步用户数据<<<<<");
        log.info("开始同步用户数据 - {}", new Date());
        
        try {
            // 2. 执行业务逻辑
            userService.syncUserInfo();
            
            // 3. 记录成功日志
            log.info("用户数据同步完成");
            XxlJobHelper.log(">>>>>用户数据同步完成<<<<<");
            XxlJobHelper.handleSuccess();
            
        } catch (Exception e) {
            // 4. 记录失败日志
            log.error("用户同步异常：{}", e.getMessage(), e);
            XxlJobHelper.handleFail(e.getMessage());
        }
    }
}
```

---

## 9. 配置说明

### 9.1 主配置文件 (application.yaml)

```yaml
spring:
  application:
    name: cm-effi-layer          # 应用名称
  
  profiles:
    active: local                # 激活的环境配置
  
  main:
    allow-circular-references: true    # 允许循环依赖
    allow-bean-definition-overriding: true  # 允许Bean覆盖
  
  config:
    import:
      - optional:classpath:application-${spring.profiles.active}.yaml
      - optional:nacos:${spring.application.name}.yaml  # 从Nacos加载配置
  
  servlet:
    multipart:
      max-file-size: 100MB       # 单文件最大100MB
      max-request-size: 100MB    # 总请求最大100MB
  
  jackson:
    serialization:
      write-dates-as-timestamps: true  # 日期转时间戳

# MyBatis-Plus配置
mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true  # 下划线转驼峰
  global-config:
    db-config:
      id-type: NONE             # ID策略：自动适配
      logic-delete-value: 1     # 逻辑删除值
      logic-not-delete-value: 0 # 未删除值
    banner: false
  type-aliases-package: com.rosino.cm.effi.layer.dal.dataobject

# 多租户配置
mit:
  tenant:
    enable: false               # 关闭多租户
  swagger:
    title: 研发效能平台
    description: 研发效能度量与协同平台API
```

### 9.2 环境配置 (application-local.yaml)

```yaml
spring:
  cloud:
    nacos:
      server-addr: nacos.dev.sinopharmholding-fl.com
      discovery:
        namespace: dev-yx        # 开发环境命名空间
        group: DEFAULT_GROUP
      config:
        namespace: ${spring.cloud.nacos.discovery.namespace}
        group: ${spring.cloud.nacos.discovery.group}
        file-extension: yaml
```

### 9.3 Nacos配置项

在Nacos配置中心需要配置以下内容：

```yaml
# 数据源配置
spring:
  datasource:
    url: jdbc:postgresql://xxx:5432/cm_effi_layer
    username: xxx
    password: xxx
    driver-class-name: org.postgresql.Driver

# Redis配置
spring:
  data:
    redis:
      host: xxx
      port: 6379
      password: xxx
      database: 0

# Redisson配置
spring:
  redis:
    redisson:
      config: |
        singleServerConfig:
          address: redis://xxx:6379
          password: xxx
```

---

## 10. 开发指南

### 10.1 环境准备

| 工具 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 17+ | Java开发环境 |
| Maven | 3.8+ | 项目构建工具 |
| PostgreSQL | 13+ | 数据库 |
| Redis | 6+ | 缓存服务 |
| Nacos | 2.x | 配置/注册中心 |

### 10.2 本地开发步骤

#### 步骤1：克隆项目

```bash
git clone xxx/cm-effi-layer.git
cd cm-effi-layer
```

#### 步骤2：配置Maven

创建或修改 `~/.m2/settings.xml`，配置内部仓库：

```xml
<settings>
  <mirrors>
    <mirror>
      <id>jzqh-public</id>
      <mirrorOf>*</mirrorOf>
      <url>http://10.51.3.87:8081/repository/maven-public/</url>
    </mirror>
  </mirrors>
</settings>
```

#### 步骤3：编译项目

```bash
mvn clean compile -DskipTests
```

#### 步骤4：启动项目

```bash
cd cm-effi-layer-runner
mvn spring-boot:run
```

或直接运行jar包：

```bash
java -jar cm-effi-layer-runner/target/cm-effi-layer-runner.jar
```

### 10.3 代码规范

#### 10.3.1 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 类名 | 大驼峰 | `EpicRequirementService` |
| 方法名 | 小驼峰 | `queryRequirementStats` |
| 变量名 | 小驼峰 | `projectList` |
| 常量名 | 全大写下划线 | `MAX_PAGE_SIZE` |
| 包名 | 全小写 | `com.rosino.cm.effi.layer` |

#### 10.3.2 注释规范

```java
/**
 * 需求服务接口
 * <p>
 * 提供需求相关的查询和统计功能
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
public interface EpicRequirementService {
    
    /**
     * 查询需求状态统计
     *
     * @return 按状态分组的需求数量统计
     */
    List<RequirementStatsGroupVO> queryRequirementStats();
}
```

### 10.4 新增功能开发流程

```
1. 定义实体类 (DAL层)
   └── 在 cm-effi-layer-dal/entity 下创建 DO 类

2. 创建Mapper接口 (DAL层)
   └── 在 cm-effi-layer-dal/mapper 下创建 Mapper 接口

3. 创建DTO/VO (Common层)
   └── 在 cm-effi-layer-common 的 dto/vo 下创建数据对象

4. 定义服务接口 (Service层)
   └── 在 cm-effi-layer-service 下创建 Service 接口

5. 实现服务逻辑 (Service层)
   └── 在 cm-effi-layer-service/impl 下实现 Service

6. 创建控制器 (Controller层)
   └── 在 cm-effi-layer-controller 下创建 Controller
```

---

## 11. 部署指南

### 11.1 构建部署包

```bash
# 编译打包
mvn clean package -DskipTests

# 生成的jar包位置
# cm-effi-layer-runner/target/cm-effi-layer-runner.jar
```

### 11.2 Docker部署

创建 `Dockerfile`：

```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app

COPY cm-effi-layer-runner/target/cm-effi-layer-runner.jar app.jar

ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms512m -Xmx1024m"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

构建和运行：

```bash
# 构建镜像
docker build -t cm-effi-layer:latest .

# 运行容器
docker run -d \
  --name cm-effi-layer \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  cm-effi-layer:latest
```

### 11.3 环境变量配置

| 变量名 | 说明 | 示例值 |
|--------|------|--------|
| `SPRING_PROFILES_ACTIVE` | 激活的环境 | `prod` |
| `NACOS_SERVER_ADDR` | Nacos地址 | `nacos.prod.xxx.com:8848` |
| `NACOS_NAMESPACE` | Nacos命名空间 | `prod` |
| `JAVA_OPTS` | JVM参数 | `-Xms512m -Xmx1024m` |

---

## 附录

### A. 常见问题

#### Q1: 项目启动失败，提示无法连接Redis

**原因**：本地没有Redis服务，或Nacos配置未正确加载。

**解决方案**：
1. 确保本地Redis服务已启动
2. 检查Nacos配置中心的Redis配置是否正确
3. 确认当前环境能访问Nacos服务器

#### Q2: Maven依赖下载失败

**原因**：内部仓库使用HTTP协议，Maven 3.8+默认阻止HTTP仓库。

**解决方案**：在Maven的settings.xml中配置镜像，或使用项目提供的settings.xml。

#### Q3: 编译时MapStruct生成的代码报错

**原因**：Lombok和MapStruct的处理器顺序问题。

**解决方案**：确保pom.xml中的annotationProcessorPaths顺序正确（Lombok在前，MapStruct在后）。

### B. 相关文档链接

- Spring Boot官方文档: https://spring.io/projects/spring-boot
- MyBatis-Plus官方文档: https://baomidou.com/
- Nacos官方文档: https://nacos.io/zh-cn/docs/quick-start.html
- XXL-Job官方文档: https://www.xuxueli.com/xxl-job/

### C. 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0.0 | 2025-08 | 初始版本，需求管理功能 |
| 1.1.0 | 2025-09 | 新增年度账单功能 |
| 1.2.0 | 2025-10 | 新增效能看板功能 |

---

> 文档版本：v1.0
> 更新日期：2025-03-17
> 作者：AI助手
