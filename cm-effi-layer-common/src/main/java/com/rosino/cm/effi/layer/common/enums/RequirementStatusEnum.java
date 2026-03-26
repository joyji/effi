package com.rosino.cm.effi.layer.common.enums;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.*;

/**
 * <p>
 * 需求状态枚举
 * </p>
 *
 * @author pengxuejian
 * @since 2025-08-05
 */
@Getter
@AllArgsConstructor
public enum RequirementStatusEnum {

    EVALUATING("EVALUATING", "待评估", 1),
    IN_POOL("IN_POOL", "需求入池", 2),
    ANALYZING("ANALYZING", "需求分析", 3),
    TO_BE_CONFIRMED("TO_BE_CONFIRMED", "需求待确认", 4),
    CONFIRMED("CONFIRMED", "需求已确认", 5),
    DEVELOPMENT("DEVELOPMENT", "需求研发", 6),
    TO_BE_PRODUCT_ACCEPTANCE("TO_BE_PRODUCT_ACCEPTANCE", "待产品验收", 7),
    TO_BE_USER_ACCEPTANCE("TO_BE_USER_ACCEPTANCE", "待用户验收", 8),
    USER_ACCEPTED("USER_ACCEPTED", "用户已验收", 9),
    IN_PRODUCTION("IN_PRODUCTION", "需求投产", 10),
    ONLINE("ONLINE", "已上线", 11),
    SUSPENDED("SUSPENDED", "需求挂起", 12),
    REJECTED("REJECTED", "需求拒绝", 13),
    CANCELLED("CANCELLED", "需求取消", 14);

    private final String value;
    private final String name;
    private final int sort;

    private static final Map<String, RequirementStatusEnum> VALUE_LOOK_UP = new HashMap<>(values().length);

    static {
        for (RequirementStatusEnum status : EnumSet.allOf(RequirementStatusEnum.class)) {
            VALUE_LOOK_UP.put(status.value, status);
        }
    }

    public static List<String> requirementStatusConvert(String requirementStatusGroup){
        if(Objects.isNull(requirementStatusGroup)){
            return Collections.emptyList();
        }
        List<String> requirementStatus =new ArrayList<>();
        switch (requirementStatusGroup){
            case "TO_BE_EVALUATED":
                requirementStatus.add(EVALUATING.getName());
                requirementStatus.add(SUSPENDED.getName());
                break;
            case "IN_POOL":
                requirementStatus.add(IN_POOL.getName());
                break;
            case "ANALYZING":
                requirementStatus.add(ANALYZING.getName());
                requirementStatus.add(TO_BE_CONFIRMED.getName());
                requirementStatus.add(CONFIRMED.getName());
                break;
            case "TO_BE_SCHEDULED":
                requirementStatus.add(CONFIRMED.getName());
            case "DEVELOPMENT":
                requirementStatus.add(DEVELOPMENT.getName());
                requirementStatus.add(TO_BE_PRODUCT_ACCEPTANCE.getName());
            case "TO_BE_ACCEPTED":
                requirementStatus.add(TO_BE_USER_ACCEPTANCE.getName());
                requirementStatus.add(USER_ACCEPTED.getName());
            case "IN_PRODUCTION":
                requirementStatus.add(IN_PRODUCTION.getName());
                requirementStatus.add(ONLINE.getName());
        }
        return requirementStatus;
    }

    /**
     * 获取所有需求状态的value值列表
     * @return 所有状态value的列表
     */
    public static List<String> getAllStatus() {
        List<String> values = new ArrayList<>();
        for (RequirementStatusEnum status : EnumSet.allOf(RequirementStatusEnum.class)) {
            values.add(status.name);
        }
        return values;
    }
}
