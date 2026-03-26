package com.rosino.cm.effi.layer.common.vo.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理后台 - 科室简要信息 Response VO
 *
 * @author qoder
 * @since 2026-03-17
 */
@Schema(description = "管理后台 - 科室简要信息 Response VO")
@Data
public class DeptSimpleRespVO {

    @Schema(description = "科室ID", example = "100")
    private Long id;

    @Schema(description = "科室名称", example = "前端研发部")
    private String name;
}
