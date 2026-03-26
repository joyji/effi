package com.rosino.cm.effi.layer.dal.entity.rosino.report;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报表模块配置实体
 *
 * @author qoder
 * @since 2026-03-26
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_cmel_report_module")
@KeySequence("t_cmel_report_module_id_seq")
public class ReportModuleDO extends BaseDO {

    /**
     * 主键ID
     */
    @TableId
    private Long id;

    /**
     * 模块名称
     */
    private String name;

    /**
     * 模块编码（唯一标识）
     */
    private String code;

    /**
     * 图标
     */
    private String icon;

    /**
     * 模块描述
     */
    private String description;

    /**
     * 路由路径
     */
    private String routePath;

    /**
     * 可见角色编码，逗号分隔（为空则所有人可见）
     */
    private String roleCodes;

    /**
     * 排序值
     */
    private Integer sort;

    /**
     * 状态（0-启用 1-禁用）
     */
    private Integer status;

}
