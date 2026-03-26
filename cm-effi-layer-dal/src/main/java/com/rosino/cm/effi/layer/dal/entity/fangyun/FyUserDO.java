package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-27 16:49
 * @Description：
 */
@Data
@TableName("o_handUpload_user")
public class FyUserDO {

    private String fcOrgId;
    private String fcOriUuid;
    private Integer fcDeleted;
    private LocalDateTime fcUpdateTime;
    private LocalDateTime fcCreateTime;
    private String fcSourceInstance;
    @TableField("deptId")
    private String deptId;
    private String position;

    @TableField("userId")
    private String userId;
    private String id;
    private String name;
    private String status;
    @TableField("orgNum")
    private String orgNum;
    private String email;
    @TableField("orgRootId")
    private String orgRootId;
}
