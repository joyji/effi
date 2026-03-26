package com.rosino.cm.effi.layer.controller.app;

import com.rosino.biz.mit.framework.common.pojo.CommonResult;
import com.rosino.cm.effi.layer.dal.entity.rosino.EnumDictDO;
import com.rosino.cm.effi.layer.service.EnumDictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.rosino.biz.mit.framework.common.pojo.CommonResult.success;


/**
 * <p>
 * 枚举字典表 前端控制器
 * </p>
 *
 * @author pengxuejian
 * @since 2025-07-24
 */
@Tag(name = "枚举字典前端控制器")
@Slf4j
@RestController
@RequestMapping("/enumDict")
public class EnumDictController {

    @Autowired
    private EnumDictService enumDictService;

    @Operation(summary = "获取字典列表")
    @GetMapping("/list")
    public CommonResult list() {
        return success(enumDictService.lambdaQuery()
                .eq(EnumDictDO::getDeleted, 0).list());
    }

    @Operation(summary = "根据类型获取字典项")
    @GetMapping("/byType/{type}")
    public CommonResult getByType(@PathVariable String type) {
        return success(enumDictService.lambdaQuery()
                .eq(EnumDictDO::getDictType, type)
                .eq(EnumDictDO::getDeleted, 0)
                .list());
    }

    @Operation(summary = "添加字典项")
    @PostMapping
    public CommonResult add(@RequestBody EnumDictDO enumDict) {
        return  success(enumDictService.save(enumDict));
    }

    @Operation(summary = "更新字典项")
    @PutMapping
    public CommonResult update(@RequestBody EnumDictDO enumDict) {
        return  success(enumDictService.updateById(enumDict));
    }

    @Operation(summary = "删除字典项")
    @DeleteMapping("/{id}")
    public CommonResult delete(@PathVariable Long id) {
        return  success(enumDictService.removeById(id));
    }

    @Operation(summary = "批量删除字典项")
    @DeleteMapping("/batch")
    public CommonResult deleteBatch(@RequestBody List<Long> ids) {
        return  success(enumDictService.removeByIds(ids));
    }

    @Operation(summary = "获取字典类型列表")
    @GetMapping("/types")
    public CommonResult getTypes() {
        return success(enumDictService.lambdaQuery()
                .eq(EnumDictDO::getDeleted, 0).list().stream()
                .map(EnumDictDO::getDictType)
                .distinct()
                .toList());
    }
}
