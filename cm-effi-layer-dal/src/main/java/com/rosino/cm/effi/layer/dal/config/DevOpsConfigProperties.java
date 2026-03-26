package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * @Author: yangxin
 * @CreateTime: 2025-08-21 13:39
 * @Description：
 */
@ConfigurationProperties(prefix = "devops.config")
@Validated
@Data
@Configuration
public class DevOpsConfigProperties {

    private String accessToken;

    //获取成员url
    private String programMemberUrl;

}

