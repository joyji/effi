package com.rosino.cm.effi.layer.controller.app.heima;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.framework.common.pojo.PageParam;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.biz.mit.framework.web.core.util.WebFrameworkUtils;
import com.rosino.cm.effi.layer.common.vo.heima.ThankYouCreateReqVO;
import com.rosino.cm.effi.layer.common.vo.heima.ThankYouRespVO;
import com.rosino.cm.effi.layer.service.heima.ThankYouService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import java.util.List;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

@Tag(name = "【黑马大赛】感谢留言接口")
@Slf4j
@RestController
@RequestMapping("/layer/heima/thank-you")
@Validated
@PermitAll
public class ThankYouController {

    @Autowired
    private ThankYouService thankYouService;

    @Operation(summary = "发送感谢留言")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> createThankYou(@RequestBody @Valid ThankYouCreateReqVO reqVO) {
        return success(thankYouService.createThankYou(reqVO));
    }

    @Operation(summary = "获取我收到的感谢")
    @GetMapping("/received")
    @PermitAll
    public CommonResult<List<ThankYouRespVO>> getReceivedThankYouPage(@RequestParam(required = false, defaultValue = "") String oneId) {
        if (StringUtils.isBlank(oneId)){
            oneId = WebFrameworkUtils.getLoginUserUniqueId();
        }
        return success(thankYouService.getReceivedThankYouPage(oneId));
    }

    @Operation(summary = "获取我发出的感谢")
    @GetMapping("/sent")
    @PermitAll
    public CommonResult<List<ThankYouRespVO>> getSentThankYouPage(@RequestParam(required = false, defaultValue = "") String oneId) {
        if (StringUtils.isBlank(oneId)){
            oneId = WebFrameworkUtils.getLoginUserUniqueId();
        }
        return success(thankYouService.getSentThankYouPage(oneId));
    }
}
