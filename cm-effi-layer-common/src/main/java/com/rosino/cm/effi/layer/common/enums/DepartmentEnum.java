package com.rosino.cm.effi.layer.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public enum DepartmentEnum {

    GGYL("公共医疗事业部", "前台部门", 1),
    MSJK("民生健康事业部", "前台部门", 2),
    JKZZ("健康制造事业部", "前台部门", 3),
    YLFU("医疗服务事业部", "前台部门", 4),
    FKB("风控部", "中台部门", 5),
    ZJB("资金部", "中台部门", 6),
    ZCGLB("资产管理部", "中台部门", 7),
    ZLYYB("战略运营部", "后台部门", 8),
    RLZYB("人力资源部", "后台部门", 9),
    CWB("财务部", "后台部门", 10),
    XXB("信息部", "后台部门", 11),
    FLJH("法律合规稽核部（纪检监督室）", "后台部门", 12),
    DQ("党群工作部/党委组织部", "后台部门", 13),
    BGS("办公室", "后台部门", 14),
    RHBL("国药汇融（上海）医疗科技有限公司", "子公司", 15),
    YLKJ("国药融汇（上海）商业保理有限公司", "子公司", 16),
    XNY("国曜（广州）新能源科技有限公司", "子公司", 17),
    RHYQ("国耀融汇（上海）仪器服务有限公司", "子公司", 18);

    private final String name;
    private final String type;
    private final int order;

    private static final Map<String, DepartmentEnum> NAME_TO_ENUM_MAP =
            Arrays.stream(DepartmentEnum.values())
                    .collect(Collectors.toMap(DepartmentEnum::getName, Function.identity()));

    public static DepartmentEnum getByName(String name) {
        return NAME_TO_ENUM_MAP.get(name);
    }

}
