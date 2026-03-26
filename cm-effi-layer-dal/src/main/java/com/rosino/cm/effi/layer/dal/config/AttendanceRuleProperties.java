package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import java.util.List;

/**
 * @Author: yangxin
 * @CreateTime: 2025-09-22 13:51
 * @Description：
 */
@ConfigurationProperties(prefix = "rule.attendance")
@Validated
@Data
@Configuration
public class AttendanceRuleProperties {

    private List<Long> deptId;
}
