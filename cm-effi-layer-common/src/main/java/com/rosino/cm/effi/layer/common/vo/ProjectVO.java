package com.rosino.cm.effi.layer.common.vo;

import lombok.Data;

/**
 * <p>
 *   项目清单返回VO
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class ProjectVO {

    private Long id;

    private String projectName;

    private String owner;
}
