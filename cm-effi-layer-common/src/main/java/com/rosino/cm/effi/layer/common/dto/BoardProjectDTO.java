package com.rosino.cm.effi.layer.common.dto;

import com.rosino.biz.mit.framework.common.pojo.PageParam;
import lombok.Data;

/**
 * <p>
 *    看板项目请求参数
 * </p>
 *
 * @Author pengxuejian
 * @Date 2025/8/5
 */
@Data
public class BoardProjectDTO extends PageParam {

    /**
     * 看板名称
     */
    private String boardName;

    /**
     * 项目名称
     */
    private String projectName;
}
