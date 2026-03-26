package com.rosino.cm.effi.layer.dal.entity.fangyun.staff;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户信息表
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Data
@TableName("t_cmel_user")
public class FyUserInfoDO {

    @TableId
    private Long id;

    @TableField("user_code")
    private String userCode;

    @TableField("user_name")
    private String userName;

    @TableField("department_name")
    private String departmentName;

    /**
     * 部门 ID
     */
    private Long deptId;

    /**
     * 用户邮箱
     */
    private String email;
    /**
     * 手机号码
     */
    private String mobile;

    /**
     * OneId的唯一id
     */
    private String oneId;

    /**
     * 企微的id
     */
    private String wecomId;

    /**
     * 用户性别
     *
     */
    private Integer sex;

    private Integer status;

    private String postIds;

    private LocalDate joinDate;

    private LocalDate leaveDate;

    private String userType;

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

    @TableLogic
    private Boolean deleted;
}
