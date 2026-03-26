package com.rosino.cm.effi.layer.dal.entity.rosino;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/**
 * <p>
 * 项目信息表
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@Setter
@TableName("t_cmel_project")
@KeySequence("t_cmel_project_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class ProjectDO extends BaseDO {

    @TableId
    private Long id;

    @TableField("project_code")
    private String projectCode;

    @TableField("project_name")
    private String projectName;

    @TableField("owner")
    private String owner;

    @TableField("owner_id")
    private String ownerId;

    @TableField("project_level")
    private String projectLevel;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

    @TableField("project_status")
    private String projectStatus;

    @TableField("project_type")
    private String projectType;

    @TableField("member_count")
    private String memberCount;

    @TableField("repository_count")
    private String repositoryCount;

    @TableField("related_department")
    private String relatedDepartment;
}
