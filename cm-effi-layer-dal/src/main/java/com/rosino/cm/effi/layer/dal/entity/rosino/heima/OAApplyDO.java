package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 15:34
 * @Description：OA发起流程实体
 */
@Data
@TableName("t_cmel_oa_apply")
@KeySequence("t_cmel_oa_apply_id_seq")
public class OAApplyDO {

    @TableId
    private Long id;

    // A列-工作流名称
    private String workflowName;

    // B列-用户ID(OneID)
    private String oneId;

    // C列-创建日期 + D列-创建时间 合并为创建时间
    private LocalDateTime createTime;

}
