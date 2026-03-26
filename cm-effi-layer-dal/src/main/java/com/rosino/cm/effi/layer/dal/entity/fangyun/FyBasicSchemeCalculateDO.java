package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 方云 - 绩效方案计算记录表
 */
@Data
@TableName("m_basic_scheme_calculate")
public class FyBasicSchemeCalculateDO {

    @TableId
    private String id;

    /** 企业编号 */
    @TableField("org_id")
    private String orgId;

    /** 绩效方案id */
    @TableField("scheme_id")
    private String schemeId;

    /** 绩效方案版本号 */
    @TableField("scheme_version")
    private Integer schemeVersion;

    /** 状态（1：待发布；2：已发布） */
    private String status;

    /** 计算状态（1：计算中；2：计算完成；3：计算失败） */
    @TableField("calculate_status")
    private String calculateStatus;

    /**
     * 计算时间类型（1：月份；2：季度；3：半年；4：年度；5：自定义）
     */
    @TableField("time_type")
    private String timeType;

    /**
     * 记录计算时间类型具体值
     * 月份：202311；季度：2023Q1；半年：2023H1；年度：2023；自定义：2023100520231104
     */
    @TableField("time_cycle")
    private String timeCycle;

    /** 年 */
    private String year;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    /** 计算方式（1：按员工数据统计；2：按照节点统计；3：按项目数据统计） */
    @TableField("calculate_mode")
    private String calculateMode;

    @TableField("calculate_time")
    private LocalDateTime calculateTime;

    @TableField("finish_time")
    private LocalDateTime finishTime;

    /** 删除标识（1：正常；2：删除） */
    @TableField("delete_flag")
    private String deleteFlag;

    @TableField("created_time")
    private LocalDateTime createdTime;
}
