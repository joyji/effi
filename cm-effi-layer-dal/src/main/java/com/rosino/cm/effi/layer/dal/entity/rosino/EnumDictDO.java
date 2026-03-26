package com.rosino.cm.effi.layer.dal.entity.rosino;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 枚举字典表
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@Setter
@TableName("t_cmel_enum_dict")
@KeySequence("t_cmel_enum_dict_id_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写
public class EnumDictDO extends BaseDO {

    @TableId
    private Long id;

    @TableField("dict_type")
    private String dictType;

    @TableField("dict_code")
    private String dictCode;

    @TableField("dict_value")
    private String dictValue;

    @TableField("dict_desc")
    private String dictDesc;

    @TableField("sort_num")
    private Integer sortNum;

    @TableField("remark")
    private String remark;

}
