package com.rosino.cm.effi.layer.dal.entity.rosino.itsm;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * <p>
 * ITSM工作日志表
 * </p>
 *
 * @author ex-caotan
 * @since 2025-08-08
 */
@Getter
@Setter
@TableName("t_cmel_itsm_worklog")
@KeySequence("t_cmel_itsm_worklog_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class ItsmWorklogDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;

    /**
     * 原请求id
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 记录人
     */
    @TableField("owner_name")
    private String ownerName;

    /**
     * 开始时间
     */
    @TableField("start_time")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 花费时长，单位：小时
     */
    @TableField("spent_hour")
    private String spentHour;

    /**
     * 描述信息
     */
    @TableField("description")
    private String description;

}
