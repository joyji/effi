package com.rosino.cm.effi.layer.controller.app.wecom;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.common.vo.dashboard.DashboardPendingVO;
import com.spholdingfl.base.interf.facade.external.feign.dto.tools.wecom.res.common.WeComAccessTokenResDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.rosino.cm.effi.layer.client.third.WecomAccessTokenClientService;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-11 11:31
 * @Description：
 */
@Tag(name = "移动端-企微")
@Slf4j
@RestController
@RequestMapping("/layer/wecom")
@PermitAll
public class WecomController {

    @Autowired
    private WecomAccessTokenClientService wecomAccessTokenClientService;

    @Operation(summary = "获取token")
    @GetMapping("/getAgentToken")
    @PermitAll
    public CommonResult<WeComAccessTokenResDTO> queryDashboardPending(@RequestParam("agentId") String agentId) {
        WeComAccessTokenResDTO result = wecomAccessTokenClientService.getWeComAccessTokenByAgentId(agentId);
        return success(result);
    }
}
