package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * @Description: 效能指标系统配置
 */
@ConfigurationProperties(prefix = "metric")
@Validated
@Data
@Configuration
public class MetricProperties {

    /**
     * 登录接口地址
     */
    private String loginUrl;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 请求token
     */
    private String token;

    /**
     * 来源标识
     */
    private String from;
}
