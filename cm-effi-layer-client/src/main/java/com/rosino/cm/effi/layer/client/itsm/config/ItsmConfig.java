package com.rosino.cm.effi.layer.client.itsm.config;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @program: Itsm 基础配置
 * @author: ex-caotan
 * @create: 2025-12-04 9:53
 */
@ConfigurationProperties(prefix = "itsm.config")
@Configuration
@Data
public class ItsmConfig {

    @Schema(description = "认证token", example = "869C8D83-A963-4363-B14B-1A6F19E5349E")
    private String authtoken;

    @Schema(description = "api地址", example = "https://itsm.rosino.com/api/v3/requests")
    private String apiRequestsUrl;

    @Schema(description = "api地址", example = "https://itsm.rosino.com/api/v3/requests/{}/request_detail")
    private String apiRequestDetailUrl;

    @Schema(description = "api地址", example = "https://itsm.rosino.com/api/v3/requests/{}/history")
    private String apiRequestHistoryUrl;

    @Schema(description = "api地址", example = "https://itsm.rosino.com/api/v3/requests/{}/worklogs")
    private String apiRequestWorklogUrl;

    @Schema(description = "缺陷类别候选名称，多个用,分割", example = "系统缺陷")
    private String bugCategoryNames;

    @Schema(description = "itsm请求初始参数", example = "{\"list_info\":{\"row_count\":\"25\",\"start_index\":1,\"get_total_count\":true,\"search_criteria\":[{\"field\":\"technician.name\",\"value\":\"江浪\",\"condition\":\"contains\",\"logical_operator\":\"AND\"}],\"sort_field\":\"priority.name\",\"sort_order\":\"asc\",\"filter_by\":{\"id\":59},\"fields_required\":[\"requester\",\"created_time\",\"site\",\"is_service_request\",\"subject\",\"technician\",\"id\",\"priority\",\"due_by_time\",\"status\",\"group\",\"template\",\"category\",\"short_description\",\"has_attachments\",\"created_time\",\"responded_time\",\"completed_time\",\"resolved_time\",\"due_by_time\",\"is_overdue\",\"is_first_response_overdue\",\"status.in_progress\",\"status.stop_timer\",\"first_response_due_by_time\",\"is_fcr\",\"onhold_scheduler.change_to_status\",\"onhold_scheduler.scheduled_time\",\"onhold_scheduler.held_by\",\"is_read\",\"cancel_requested_is_pending\",\"lifecycle\"]}}")
    private String inputDataParam;
}
