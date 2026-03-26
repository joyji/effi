package com.rosino.cm.effi.layer.dal.entity.fangyun;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 方云 - 人才评估定性得分表
 */
@Data
@TableName("t_cmel_subjective_score")
public class FySubjectiveScoreDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** oneID，人员唯一标识 */
    private String oneId;

    /** 域账号 / 工号 */
    private String accountId;

    /** 行为规范得分 */
    private Integer behaviorScore;

    /** 交付质量得分 */
    private Integer deliveryQualityScore;

    /** 创新与贡献分 */
    private Integer innovationContributionScore;

    /** 重大问题分（扣分为负值） */
    private Integer majorIssueScore;

    /** 团队管理分 */
    private Integer teamManagementScore;

    /** 评分日期（月末日期） */
    private LocalDate evaluationDate;
}
