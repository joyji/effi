package com.rosino.cm.effi.layer.dal.entity.rosino.staff;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;

import java.time.LocalDate;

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
@KeySequence("t_cmel_user_id_seq")
public class UserDO extends BaseDO {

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

    private String workNo;

    private String parentWorkNo;

    private String tags;

    private LocalDate joinGroupDate;

    /**
     * 评分负责人姓名
     */
    private String scorerName;

    /**
     * 评分负责人工号
     */
    private String scorerCode;

    /**
     * 职能（研发/测试/其他）
     */
    private String jobFunction;
}
