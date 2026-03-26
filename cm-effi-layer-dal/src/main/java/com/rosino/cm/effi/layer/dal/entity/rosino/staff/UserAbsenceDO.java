package com.rosino.cm.effi.layer.dal.entity.rosino.staff;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-28 17:09
 * @Description：
 */
@Data
@TableName("t_cmel_user_absence")
public class UserAbsenceDO {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String userId;

    private String userName;

    private String absenceType;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String client;

    private Boolean isFinished;

    private String flowKey;

    @TableField(
            fill = FieldFill.INSERT
    )
    private LocalDateTime createTime;
    @TableField(
            fill = FieldFill.INSERT_UPDATE
    )
    private LocalDateTime updateTime;
    @TableField(
            fill = FieldFill.INSERT,
            jdbcType = JdbcType.VARCHAR
    )
    private String creator;
    @TableField(
            fill = FieldFill.INSERT_UPDATE,
            jdbcType = JdbcType.VARCHAR
    )
    private String updater;

    private int deleted;
}
