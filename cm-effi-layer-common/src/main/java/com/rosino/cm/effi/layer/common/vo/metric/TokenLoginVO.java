package com.rosino.cm.effi.layer.common.vo.metric;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * @Description: 效能指标系统登录响应 VO
 */
@Schema(description = "效能指标系统登录响应 VO")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenLoginVO implements Serializable {

    @Schema(description = "响应码（0=成功，非0=失败）")
    private Integer code;

    @Schema(description = "成功提示信息")
    private String msg;

    @Schema(description = "用户核心信息")
    private UserData data;

    @Schema(description = "扩展字段Map，存储登录凭证")
    private Map<String, Object> map;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserData implements Serializable {
        
        @Schema(description = "用户ID")
        private String userId;

        @Schema(description = "用户名")
        private String username;

        @Schema(description = "邮箱")
        private String email;

        @Schema(description = "用户状态（1=启用，0=禁用）")
        private Integer status;

        @Schema(description = "所属企业ID")
        private String orgId;

        @Schema(description = "数据源标识")
        private String datasource;

        @Schema(description = "是否平台超级管理员")
        private Boolean superAdmin;

        @Schema(description = "用户私有参数集合")
        private Map<String, Object> params;
    }

    /**
     * 获取 token
     */
    public String getToken() {
        if (map != null && map.containsKey("token")) {
            return String.valueOf(map.get("token"));
        }
        return null;
    }
}
