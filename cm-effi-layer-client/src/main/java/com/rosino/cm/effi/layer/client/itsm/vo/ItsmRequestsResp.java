package com.rosino.cm.effi.layer.client.itsm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "requests接口响应报文 Response VO")
@Data
public class ItsmRequestsResp {
    private List<ResponseStatus> response_status;
    private ListInfo list_info;
    private List<RequestInfo> requests;

    @Data
    public static class ResponseStatus {
        private Integer status_code;
        private String status;
    }

    @Data
    public static class ListInfo {
        private Boolean has_more_rows;
        private Integer start_index;
        private Integer row_count;
    }

    @Data
    public class RequestInfo {
        private User requester;
        private Template template;
        private String short_description;
        private TimeInfo created_time;
        private String subject;
        private Boolean is_overdue;
        private User technician;
        private Priority priority;
        private User created_by;
        private TimeInfo due_by_time;
        private Object response_time_elapsed;
        private Object site;
        private Boolean is_service_request;
        private Category category;
        /**
         * 此字段是通过request_detail 接口填充的
         */
        private String subcategoryName;
        private Boolean cancel_requested_is_pending;
        private Boolean cancel_requested;
        private String id;
        private Status status;
        private Group group;
    }

    @Data
    public class Category {
        private String name;
        private String id;
    }

    @Data
    public class User {
        private String email_id;
        private String phone;
        private String name;
        private String mobile;
        private ProfilePic profile_pic;
        private Boolean is_vipuser;
        private String id;
        private Department department;
    }

    @Data
    public class Department {
        private Object department_head;
        private Object site;
        private Boolean is_deleted;
        private String name;
        private String id;
    }

    @Data
    public class ProfilePic {
        private String content_url;
    }

    @Data
    public class Template {
        private Boolean is_service_template;
        private ServiceCategory service_category;
        private String name;
        private String id;
    }

    @Data
    public class ServiceCategory {
        private String id;
    }

    @Data
    public class Priority {
        private String color;
        private String name;
        private String id;
    }

    @Data
    public class Status {
        private String color;
        private String name;
        private String id;
    }

    @Data
    public class Group {
        private Object site;
        private String name;
        private String id;
    }

    @Data
    public class TimeInfo {
        private String display_value;
        private String value;
    }
}