package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-10-29 13:53
 * @Description：
 */
@ConfigurationProperties(prefix = "rule.dept")
@Validated
@Data
@Configuration
public class DeptRuleProperties {

    private Long parentId;
}
