package com.rosino.cm.effi.layer.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 项目类型枚举。
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@AllArgsConstructor
public enum ProjectTypeEnum {

    PROJECT_LIST("PROJECT_LIST", "标准项目"),
    AGILE_PROJECT("AGILE_PROJECT", "敏捷项目"),
    BOARD_PROJECT("BOARD_PROJECT", "看板项目"),
    OTHER_PROJECT("OTHER_PROJECT", "其他项目")
    ;
    private final String value;
    private final String name;


    private static final Map<String, ProjectTypeEnum> VALUE_LOOK_UP = new HashMap<>(values().length);

    static {
        for (ProjectTypeEnum type : EnumSet.allOf(ProjectTypeEnum.class)) {
            VALUE_LOOK_UP.put(type.value, type);
        }
    }

    /**
     * 获取枚举名称
     * @param value key
     * @return string
     */
    public static String getName(String value) {
        ProjectTypeEnum typeEnum = VALUE_LOOK_UP.get(value);
        if (null != typeEnum) {
            return typeEnum.getName();
        }
        throw new RuntimeException("项目类型枚举名称获取异常");
    }
    
}
