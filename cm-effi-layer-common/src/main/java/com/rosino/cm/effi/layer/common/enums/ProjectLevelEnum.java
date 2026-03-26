package com.rosino.cm.effi.layer.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

/**
 * <p>
 * 项目分级枚举
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@AllArgsConstructor
public enum ProjectLevelEnum {

    COMPANY_KEY("COMPANY_KEY", "公司重点"),
    DEPARTMENT_KEY("DEPARTMENT_KEY", "部门重点"),
    GENERAL_PROJECT("GENERAL_PROJECT", "一般项目"),
    REGULAR_ITERATION("REGULAR_ITERATION", "常规迭代");

    private final String value;
    private final String name;

    private static final Map<String, ProjectLevelEnum> VALUE_LOOK_UP = new HashMap<>(values().length);

    static {
        for (ProjectLevelEnum priority : EnumSet.allOf(ProjectLevelEnum.class)) {
            VALUE_LOOK_UP.put(priority.value, priority);
        }
    }

    public static List<String> getAllProjectLevel() {
        List<String> values = new ArrayList<>();
        for (ProjectLevelEnum projectLevel : EnumSet.allOf(ProjectLevelEnum.class)) {
            values.add(projectLevel.name);
        }
        return values;
    }
}
