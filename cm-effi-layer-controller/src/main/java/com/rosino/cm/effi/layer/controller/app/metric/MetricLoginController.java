package com.rosino.cm.effi.layer.controller.app.metric;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.client.metric.MetricClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * <p>
 * 效能指标系统登录 前端控制器
 * </p>
 */
@Tag(name = "【效能指标系统登录控制器】")
@Slf4j
@RestController
@RequestMapping("/layer/metric")
public class MetricLoginController {

    @Autowired
    private MetricClientService metricClientService;

    /**
     * 获取效能指标系统登录token
     *
     * @return token
     */
    @Operation(summary = "获取效能指标系统登录token")
    @GetMapping("/getLoginToken")
    @PermitAll
    public CommonResult<String> getLoginToken() {
        log.info("获取效能指标系统登录token");
        
        String loginToken = metricClientService.getLoginToken();
        
        if (loginToken != null) {
            return success(loginToken);
        } else {
            return CommonResult.error(500, "获取登录token失败");
        }
    }
}
