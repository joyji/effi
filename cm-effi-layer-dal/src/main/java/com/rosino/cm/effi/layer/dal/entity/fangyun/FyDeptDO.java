package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-29 13:47
 * @Description：
 */
@Data
@TableName("o_handUpload_department")
public class FyDeptDO {


    /**
     * 组织ID，主键之一
     */
    private String fcOrgId;

    /**
     * 原始UUID，主键之一
     */
    private String fcOriUuid;

    /**
     * 删除标志
     */
    private Integer fcDeleted;

    /**
     * 更新时间（系统字段）
     */
    private Date fcUpdateTime;

    /**
     * 创建时间（系统字段）
     */
    private Date fcCreateTime;

    /**
     * 数据来源实例
     */
    private String fcSourceInstance;

    /**
     * 部门ID
     */
    private String id;

    /**
     * 部门名称
     */
    private String name;

    /**
     * 部门状态
     */
    private String status;

    /**
     * 部门层级
     */
    private String level;

    /**
     * 上级部门ID
     */
    @TableField("parentId")
    private String parentId;

    /**
     * 上级部门名称
     */
    @TableField("parentName")
    private String parentName;

    /**
     * 更新时间（业务字段）
     */
    @TableField("updateTime")
    private Date updateTime;

    /**
     * 部门简称
     */
    @TableField("shortname")
    private String shortname;
}
