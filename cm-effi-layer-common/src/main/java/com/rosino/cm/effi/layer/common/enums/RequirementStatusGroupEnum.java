package com.rosino.cm.effi.layer.common.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <p>
 * 需求状态分组枚举
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@AllArgsConstructor
public enum RequirementStatusGroupEnum {

    TO_BE_EVALUATED("TO_BE_EVALUATED", "待评估"),
    IN_POOL("IN_POOL", "需求池"),
    ANALYZING("ANALYZING", "分析中"),
    TO_BE_SCHEDULED("TO_BE_SCHEDULED", "待排期"),
    DEVELOPMENT("DEVELOPMENT", "研发中"),
    TO_BE_ACCEPTED("TO_BE_ACCEPTED", "待验收"),
    IN_PRODUCTION("IN_PRODUCTION", "已投产");

    private final String value;
    private final String name;
}
