package com.rosino.cm.effi.layer.controller.admin.metric;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricSchemePublishDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeDetailVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricSchemeVO;
import com.rosino.cm.effi.layer.service.metric.MetricSchemeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * 指标方案版本管理 Controller
 *
 * @author jiying
 * @since 2026-03-19
 */
@Tag(name = "【指标方案版本管理】")
@Slf4j
@RestController
@RequestMapping("/layer/metric-scheme")
@PermitAll
public class MetricSchemeController {

    @Autowired
    private MetricSchemeService metricSchemeService;

    @Operation(summary = "发布方案（从角色指标模板生成快照）")
    @PostMapping("/publish")
    @PermitAll
    public CommonResult<Long> publish(
            @RequestParam(required = false) String roleType,
            @RequestBody(required = false) MetricSchemePublishDTO dto) {
        MetricSchemePublishDTO publishDTO = dto != null ? dto : new MetricSchemePublishDTO();
        if (publishDTO.getRoleType() == null || publishDTO.getRoleType().isEmpty()) {
            publishDTO.setRoleType(roleType);
        }
        if (publishDTO.getRoleType() == null || publishDTO.getRoleType().isEmpty()) {
            throw new IllegalArgumentException("roleType不能为空");
        }
        Long id = metricSchemeService.publish(publishDTO);
        return success(id);
    }

    @Operation(summary = "根据角色类型获取最新已发布方案")
    @GetMapping("/latest")
    @PermitAll
    public CommonResult<MetricSchemeVO> getLatest(@RequestParam String roleType) {
        MetricSchemeVO result = metricSchemeService.getLatestByRoleType(roleType);
        return success(result);
    }

    @Operation(summary = "根据ID查询方案详情（含明细）")
    @GetMapping("/detail")
    @PermitAll
    public CommonResult<MetricSchemeDetailVO> getDetail(@RequestParam Long id) {
        MetricSchemeDetailVO result = metricSchemeService.getDetailById(id);
        return success(result);
    }

    @Operation(summary = "分页查询方案列表")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<MetricSchemeVO>> page(
            @RequestParam(required = false) String roleType,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<MetricSchemeVO> result = metricSchemeService.page(roleType, pageNo, pageSize);
        return success(result);
    }

}
