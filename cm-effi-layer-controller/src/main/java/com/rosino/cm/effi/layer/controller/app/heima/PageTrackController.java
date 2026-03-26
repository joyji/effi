package com.rosino.cm.effi.layer.controller.app.heima;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.common.vo.heima.PageTrackReqVO;
import com.rosino.cm.effi.layer.service.heima.PageTrackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

@Tag(name = "黑马 - 页面埋点")
@RestController
@RequestMapping("/layer/heima/track")
@PermitAll
public class PageTrackController {

    @Autowired
    private PageTrackService pageTrackService;

    @PostMapping("/page")
    @Operation(summary = "上报页面访问数据")
    @PermitAll
    public CommonResult<Boolean> trackPage(@Valid @RequestBody PageTrackReqVO reqVO) {
        pageTrackService.trackPage(reqVO);
        return success(true);
    }

}
