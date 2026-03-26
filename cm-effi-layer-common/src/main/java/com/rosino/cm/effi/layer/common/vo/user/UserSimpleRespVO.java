package com.rosino.cm.effi.layer.common.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 用户简要信息 Response VO
 *
 * @author qoder
 * @since 2026-03-17
 */
@Schema(description = "管理后台 - 用户简要信息 Response VO")
@Data
public class UserSimpleRespVO {

    @Schema(description = "用户ID", example = "4801")
    private Long id;

    @Schema(description = "工号", example = "RD20210101")
    private String userCode;

    @Schema(description = "姓名", example = "张伟")
    private String userName;
}
