package com.rosino.cm.effi.layer.common.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: yangxin
 * @CreateTime: 2025-11-09 20:23
 * @Description：
 */
@Data
public class IssuePointTimeDTO {

    private String targetId;

    private String status;

    private String userName;

    private LocalDateTime pointTime;
}
