package com.rosino.cm.effi.layer.controller.app.heima;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.framework.web.core.util.WebFrameworkUtils;
import com.rosino.cm.effi.layer.common.vo.heima.HMReportRespVO;
import com.rosino.cm.effi.layer.dal.entity.rosino.heima.LeaderReportDO;
import com.rosino.cm.effi.layer.service.heima.HeimaDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * @Author: yangxin
 * @CreateTime: 2025-12-19 15:59
 * @Description：
 */
@Tag(name = "【黑马大赛接口】")
@Slf4j
@RestController
@RequestMapping("/layer/heima/data")
@PermitAll
public class HeimaController {

    @Autowired
    private HeimaDataService heimaDataService;

    @Operation(summary = "获取年度账单报文接口")
    @GetMapping("/getReportData")
    @PermitAll
    public CommonResult<HMReportRespVO> getReportData(@RequestParam(required = false, defaultValue = "") String oneId) {
        if (StringUtils.isBlank(oneId)){
            oneId = WebFrameworkUtils.getLoginUserUniqueId();
        }
        HMReportRespVO result = heimaDataService.getReportData(oneId);
        return success(result);
    }

    @Operation(summary = "获取领导层专属报表文案接口")
    @GetMapping("/getLeaderReport")
    @PermitAll
    public CommonResult<LeaderReportDO> getLeaderReport(@RequestParam(required = false, defaultValue = "") String oneId) {
        if (StringUtils.isBlank(oneId)){
            oneId = WebFrameworkUtils.getLoginUserUniqueId();
        }
        LeaderReportDO result = heimaDataService.getLeaderReport(oneId);
        return success(result);
    }

    @Operation(summary = "保存或更新领导层专属报表文案接口")
    @PostMapping("/saveOrUpdateLeaderReport")
    @PermitAll
    public CommonResult<Boolean> saveOrUpdateLeaderReport(@RequestBody LeaderReportDO leaderReport) {
        heimaDataService.saveOrUpdateLeaderReport(leaderReport);
        return success(true);
    }

    @Operation(summary = "初始化报表缓存(同步基础资料及AI语录)")
    @PostMapping("/init-cache")
    @PermitAll
    public CommonResult<Integer> initReportCache() {
        int count = heimaDataService.initReportCache();
        return success(count);
    }
}
