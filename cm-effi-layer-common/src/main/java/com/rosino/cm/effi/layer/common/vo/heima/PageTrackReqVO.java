package com.rosino.cm.effi.layer.common.vo.heima;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Schema(description = "页面访问上报 Request VO")
@Data
public class PageTrackReqVO {

    @Schema(description = "页面名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "首页")
    @NotBlank(message = "页面名称不能为空")
    private String pageName;

    @Schema(description = "用户OneId", requiredMode = Schema.RequiredMode.REQUIRED, example = "1234567")
    private String oneId;

    @Schema(description = "页面路径", requiredMode = Schema.RequiredMode.REQUIRED, example = "/heima/index")
    @NotBlank(message = "页面路径不能为空")
    private String pageUrl;

    @Schema(description = "扩展参数 (JSON格式)")
    private Map<String, Object> params;

}
