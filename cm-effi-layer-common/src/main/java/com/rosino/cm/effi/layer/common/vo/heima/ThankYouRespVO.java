package com.rosino.cm.effi.layer.common.vo.heima;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "感谢留言 Response")
@Data
public class ThankYouRespVO {

    @Schema(description = "ID", example = "1")
    private Long id;

    @Schema(description = "发送人OneID", example = "10001002")
    private String senderOneId;

    @Schema(description = "发送人姓名", example = "李四")
    private String senderName;

    @Schema(description = "接收人OneID", example = "10001001")
    private String receiverOneId;

    @Schema(description = "接收人姓名", example = "张三")
    private String receiverName;

    @Schema(description = "感谢内容", example = "谢谢您的帮助！")
    private String content;

    @Schema(description = "标签列表")
    private List<String> tags;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
