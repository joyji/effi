package com.rosino.cm.effi.layer.common.vo;

import lombok.Data;

import java.util.List;

/**
 * <p>
 *   项目需求详情返回
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class RequirementProjectDetailVO<T> {

    private String status;

    private Integer num;

    private List<T> dataList;
}
