package com.rosino.cm.effi.layer.dal.entity.rosino.staff;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-13 13:38
 * @Description：
 */
@Data
@TableName("t_cmel_user_job")
@KeySequence("t_cmel_user_job_id_seq")
public class UserJobDO {

    @TableId
    private Long id;

    private Long userId;

    private Long postId;

    private Long deptId;

    //岗位类型 1-主岗，0-兼岗
    private int type;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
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

    private Boolean deleted;

}
