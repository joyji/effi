package com.rosino.cm.effi.layer.dal.entity.rosino.issue;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-09 11:31
 * @Description：
 */
@TableName("t_cmel_issue_point_time")
@Data
@KeySequence("t_cmel_issue_point_time_id_seq")
public class IssuePointTimeDO {

    @TableId
    private Long id;

    private String status;

    private LocalDateTime pointTime;

    private Long targetId;

    @TableField(
            fill = FieldFill.INSERT_UPDATE,
            jdbcType = JdbcType.VARCHAR
    )
    private String updater;

    private int deleted;
}
