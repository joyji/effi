package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19
 * @Description：OA流程节点数据实体
 */
@Data
@TableName("t_cmel_oa_process_node")
@KeySequence("t_cmel_oa_process_node_id_seq")
public class OAProcessNodeDO {

    @TableId
    private Long id;

    // A+B列-流程创建日期+流程创建时间
    private LocalDateTime processCreateTime;

    // C列-流程编号(流水号)
    private String processNo;

    // D列-流程名称
    private String processName;

    // E列-流程类型
    private String processType;

    // F列-操作节点
    private String operateNode;

    // G列-签字意见
    private String signOpinion;

    // H列-用户ID(OneID)
    private String oneId;

    // I列-操作类型
    private String operateType;

    // J+K列-接收日期+接收时间
    private LocalDateTime receiveTime;

    // L+M列-操作日期+操作时间
    private LocalDateTime operateTime;

    //审批时长
    private Double approveDuration;

}
