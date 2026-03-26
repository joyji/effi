package com.rosino.cm.effi.layer.dal.entity.rosino.heima;

import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.rosino.biz.mit.framework.mybatis.core.dataobject.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 页面访问埋点记录 DO
 */
@TableName(value = "t_cmel_page_track", autoResultMap = true)
@KeySequence("t_cmel_page_track_id_seq")
@Data
@EqualsAndHashCode(callSuper = true)
public class PageTrackDO extends BaseDO {

    /**
     * 自增ID
     */
    @TableId
    private Long id;

    /**
     * 用户OneID
     */
    private String oneId;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 页面名称
     */
    private String pageName;

    /**
     * 页面路径
     */
    private String pageUrl;

    /**
     * 操作系统
     */
    private String osName;

    /**
     * 浏览器名称
     */
    private String browserName;

    /**
     * 浏览器版本
     */
    private String browserVersion;

    /**
     * 是否手机 (0:否, 1:是)
     */
    private Integer isMobile;

    /**
     * 设备型号
     */
    private String deviceModel;

    /**
     * 客户端IP
     */
    private String ip;

    /**
     * 原始 User-Agent
     */
    private String ua;

    /**
     * 扩展参数
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> params;

}
