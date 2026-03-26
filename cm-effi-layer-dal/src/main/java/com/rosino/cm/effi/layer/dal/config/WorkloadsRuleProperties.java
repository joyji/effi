package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-17 19:02
 * @Description：
 */
@ConfigurationProperties(prefix = "rule.workloads")
@Validated
@Data
@Configuration
public class WorkloadsRuleProperties {

    //不用统计的白名单
    private List<String> unStaticUserIds;

    private List<Long> deptId;

    //跳转参数
    private String url;
}
