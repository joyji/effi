package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * @Author: yangxin
 * @CreateTime: 2025-06-11 17:43
 * @Description：
 */
@ConfigurationProperties(prefix = "base.interf")
@Validated
@Data
@Configuration
public class BaseInterfProperties {

    private String dictCode;

    private String gkDepartmentId;

    private String gkDepartmentName;

    private String gkUserId;

    private String gkUserName;

    private String systemCode;

    private String systemCodeKey;
}
