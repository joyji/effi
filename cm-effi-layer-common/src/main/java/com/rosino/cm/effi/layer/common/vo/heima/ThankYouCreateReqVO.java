package com.rosino.cm.effi.layer.common.vo.heima;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Schema(description = "创建感谢留言 Request")
@Data
public class ThankYouCreateReqVO {

    @Schema(description = "发送人OneID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10001001")
    @NotBlank(message = "发送人OneID不能为空")
    private String senderOneId;

    @Schema(description = "发送人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "发送人姓名不能为空")
    private String senderName;

    @Schema(description = "接收人OneID", requiredMode = Schema.RequiredMode.REQUIRED, example = "10001001")
    @NotBlank(message = "接收人OneID不能为空")
    private String receiverOneId;

    @Schema(description = "接收人姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotBlank(message = "接收人姓名不能为空")
    private String receiverName;

    @Schema(description = "感谢内容", example = "谢谢您的帮助！")
    private String content;

    @Schema(description = "标签列表", example = "[\"乐于助人\", \"高效\"]")
    private List<String> tags;
}
