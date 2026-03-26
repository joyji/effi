package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 感谢留言 DO
 */
@TableName("t_cmel_thank_you")
@KeySequence("t_cmel_thank_you_id_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class ThankYouDO extends BaseDO {

    @TableId
    private Long id;

    /**
     * 发送人OneID
     */
    private String senderOneId;

    /**
     * 发送人姓名
     */
    private String senderName;

    /**
     * 接收人OneID
     */
    private String receiverOneId;

    /**
     * 接收人姓名
     */
    private String receiverName;

    /**
     * 感谢内容
     */
    private String content;

    /**
     * 标签列表 (JSON String)
     */
    private String tags;

}
