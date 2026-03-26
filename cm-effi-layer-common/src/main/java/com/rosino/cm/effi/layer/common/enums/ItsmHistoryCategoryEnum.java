package com.rosino.cm.effi.layer.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * ITSM 工单类型。
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@AllArgsConstructor
public enum ItsmHistoryCategoryEnum {

    RECORD("record", "工单"),
    BUG("bug", "缺陷")
    ;
    private final String value;
    private final String name;


    private static final Map<String, ItsmHistoryCategoryEnum> VALUE_LOOK_UP = new HashMap<>(values().length);

    static {
        for (ItsmHistoryCategoryEnum type : EnumSet.allOf(ItsmHistoryCategoryEnum.class)) {
            VALUE_LOOK_UP.put(type.value, type);
        }
    }

    /**
     * 获取枚举名称
     * @param value key
     * @return string
     */
    public static String getName(String value) {
        ItsmHistoryCategoryEnum typeEnum = VALUE_LOOK_UP.get(value);
        if (null != typeEnum) {
            return typeEnum.getName();
        }
        throw new RuntimeException("项目类型枚举名称获取异常");
    }
    
}
