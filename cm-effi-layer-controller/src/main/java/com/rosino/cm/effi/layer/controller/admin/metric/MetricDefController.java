package com.rosino.cm.effi.layer.controller.admin.metric;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.biz.mit.framework.common.pojo.PageResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricDefDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MetricDefPageDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricDefVO;
import com.rosino.cm.effi.layer.service.metric.MetricDefService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * 指标定义管理 Controller
 *
 * @author jiying
 * @since 2026-03-19
 */
@Tag(name = "【指标定义管理】")
@Slf4j
@RestController
@RequestMapping("/layer/metric-def")
@PermitAll
public class MetricDefController {

    @Autowired
    private MetricDefService metricDefService;

    @Operation(summary = "分页查询指标定义")
    @PostMapping("/page")
    @PermitAll
    public CommonResult<PageResult<MetricDefVO>> page(@Valid @RequestBody MetricDefPageDTO pageDTO) {
        PageResult<MetricDefVO> result = metricDefService.page(pageDTO);
        return success(result);
    }

    @Operation(summary = "分页查询指标定义（GET兼容）")
    @GetMapping("/page")
    @PermitAll
    public CommonResult<PageResult<MetricDefVO>> pageByQuery(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String metricType,
            @RequestParam(required = false) String status) {
        MetricDefPageDTO pageDTO = new MetricDefPageDTO();
        pageDTO.setPageNo(pageNo);
        pageDTO.setPageSize(pageSize);
        pageDTO.setCode(code);
        pageDTO.setName(name);
        pageDTO.setMetricType(metricType);
        pageDTO.setStatus(status);
        PageResult<MetricDefVO> result = metricDefService.page(pageDTO);
        return success(result);
    }

    @Operation(summary = "查询所有指标定义（用于下拉选择）")
    @GetMapping("/list")
    @PermitAll
    public CommonResult<List<MetricDefVO>> list() {
        List<MetricDefVO> result = metricDefService.listAll();
        return success(result);
    }

    @Operation(summary = "根据ID查询指标定义")
    @GetMapping("/get")
    @PermitAll
    public CommonResult<MetricDefVO> getById(@RequestParam Long id) {
        MetricDefVO result = metricDefService.getById(id);
        return success(result);
    }

    @Operation(summary = "创建指标定义")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@Valid @RequestBody MetricDefDTO dto) {
        Long id = metricDefService.create(dto);
        return success(id);
    }

    @Operation(summary = "更新指标定义")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Void> update(@Valid @RequestBody MetricDefDTO dto) {
        metricDefService.update(dto);
        return success(null);
    }

    @Operation(summary = "删除指标定义")
    @DeleteMapping("/delete")
    @PermitAll
    public CommonResult<Void> delete(@RequestParam Long id) {
        metricDefService.delete(id);
        return success(null);
    }

}
