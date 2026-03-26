package com.rosino.cm.effi.layer.dal.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-03 19:37
 * @Description：
 */
@ConfigurationProperties(prefix = "dingding")
@Validated
@Data
@Configuration
public class DingDingProperties {

    private String appKey;

    private String appSecret;

    //请假
    private String leaveProcessCode;

    //补卡申请
    private String missProcessCode;

    //调休申请
    private String compensationProcessCode;

}
