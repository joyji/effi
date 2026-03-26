package com.rosino.cm.effi.layer.controller.admin.metric;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleItemDTO;
import com.rosino.cm.effi.layer.common.dto.metric.MetricRoleItemSaveReqDTO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricRoleItemVO;
import com.rosino.cm.effi.layer.common.vo.metric.MetricRoleVO;
import com.rosino.cm.effi.layer.service.metric.MetricRoleItemService;
import com.rosino.cm.effi.layer.service.metric.MetricRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;

/**
 * 指标角色管理 Controller
 *
 * @author jiying
 * @since 2026-03-19
 */
@Tag(name = "【指标角色管理】")
@Slf4j
@RestController
@RequestMapping("/layer/metric-role")
@PermitAll
public class MetricRoleController {

    @Autowired
    private MetricRoleService metricRoleService;

    @Autowired
    private MetricRoleItemService metricRoleItemService;

    @Operation(summary = "查询所有角色")
    @GetMapping("/list")
    @PermitAll
    public CommonResult<List<MetricRoleVO>> list() {
        List<MetricRoleVO> result = metricRoleService.listAll();
        return success(result);
    }

    @Operation(summary = "根据ID查询角色")
    @GetMapping("/get")
    @PermitAll
    public CommonResult<MetricRoleVO> getById(@RequestParam Long id) {
        MetricRoleVO result = metricRoleService.getById(id);
        return success(result);
    }

    @Operation(summary = "创建角色")
    @PostMapping("/create")
    @PermitAll
    public CommonResult<Long> create(@Valid @RequestBody MetricRoleDTO dto) {
        Long id = metricRoleService.create(dto);
        return success(id);
    }

    @Operation(summary = "更新角色")
    @PutMapping("/update")
    @PermitAll
    public CommonResult<Void> update(@Valid @RequestBody MetricRoleDTO dto) {
        metricRoleService.update(dto);
        return success(null);
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/delete")
    @PermitAll
    public CommonResult<Void> delete(@RequestParam Long id) {
        metricRoleService.delete(id);
        return success(null);
    }

    @Operation(summary = "根据角色类型查询指标清单（含指标完整信息）")
    @GetMapping("/items")
    @PermitAll
    public CommonResult<List<MetricRoleItemVO>> listItems(@RequestParam String roleType) {
        List<MetricRoleItemVO> result = metricRoleItemService.listByRoleType(roleType);
        return success(result);
    }

    @Operation(summary = "批量保存角色-指标关联（增删改一次性提交）")
    @PutMapping("/items/batch-save")
    @PermitAll
    public CommonResult<Void> batchSaveItems(
            @RequestParam String roleType,
            @Valid @RequestBody List<MetricRoleItemDTO> items) {
        metricRoleItemService.batchSave(roleType, items);
        return success(null);
    }

    @Operation(summary = "批量保存角色-指标关联（兼容前端请求体）")
    @PutMapping("/items/update")
    @PermitAll
    public CommonResult<Void> updateItems(@Valid @RequestBody MetricRoleItemSaveReqDTO reqDTO) {
        List<MetricRoleItemDTO> itemDTOList = reqDTO.getItems() == null ? List.of() :
                reqDTO.getItems().stream().map(item -> {
                    MetricRoleItemDTO dto = new MetricRoleItemDTO();
                    dto.setId(item.getId());
                    dto.setMetricDefId(item.getMetricDefId());
                    dto.setCategoryCode(item.getCategoryCode());
                    dto.setCategoryName(item.getCategoryName());
                    dto.setCategoryTotalWeight(item.getCategoryTotalWeight());
                    dto.setWeight(item.getWeight());
                    dto.setDisplayOrder(item.getDisplayOrder());
                    dto.setEnabled(item.getEnabled());
                    return dto;
                }).collect(Collectors.toList());
        metricRoleItemService.batchSave(reqDTO.getRoleType(), itemDTOList);
        return success(null);
    }

}
