package com.rosino.cm.effi.layer.common.enums;

/**
 * @Author: yangxin
 * @CreateTime: 2025-06-06 09:08
 * @Description：
 */

import com.rosino.biz.mit.framework.common.enums.RpcConstants;

/**
 * API 相关的枚举
 *
 * @author 芋道源码
 */
public class ApiConstants {

    /**
     * 服务名
     *
     * 注意，需要保证和 spring.application.name 保持一致
     */
    public static final String NAME = "cm-effi-layer";

    public static final String PREFIX = RpcConstants.RPC_API_PREFIX +  "/layer";

    public static final String VERSION = "1.0.0";

}

