package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.SystemConfigs;
import com.movie.service.SystemConfigsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统配置管理", description = "系统配置相关接口")
@RestController
@RequestMapping("/v1/system/configs")
@Validated
public class SystemConfigsController {

    @Autowired
    private SystemConfigsService systemConfigsService;

    @GetMapping
    @Operation(summary = "系统配置列表查询", description = "查询系统配置列表，支持分页和条件筛选")
    public Result<IPage<SystemConfigs>> getConfigList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "配置键") @RequestParam(required = false) String key,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<SystemConfigs> pageParam = new Page<>(page, size);
        IPage<SystemConfigs> configList = systemConfigsService.getConfigList(pageParam, key, status);
        return Result.success(configList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "系统配置详情查询", description = "根据ID查询系统配置详细信息")
    public Result<SystemConfigs> getConfigById(@Parameter(description = "配置ID") @PathVariable Integer id) {
        SystemConfigs config = systemConfigsService.getConfigById(id);
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(config);
    }

    @GetMapping("/key/{key}")
    @Operation(summary = "根据配置键查询配置", description = "根据配置键查询配置详情")
    public Result<SystemConfigs> getConfigByKey(@Parameter(description = "配置键") @PathVariable String key) {
        SystemConfigs config = systemConfigsService.getConfigByKey(key);
        if (config == null) {
            return Result.error("配置不存在");
        }
        return Result.success(config);
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有系统配置", description = "获取所有系统配置列表")
    public Result<List<SystemConfigs>> getAllConfigs() {
        List<SystemConfigs> configList = systemConfigsService.getAllConfigs();
        return Result.success(configList);
    }

    @GetMapping("/value/{key}")
    @Operation(summary = "获取配置值", description = "根据配置键获取配置值")
    public Result<String> getConfigValue(@Parameter(description = "配置键") @PathVariable String key) {
        String value = systemConfigsService.getConfigValue(key);
        return Result.success(value);
    }

    @PostMapping
    @Operation(summary = "添加系统配置", description = "添加新系统配置")
    public Result<Void> addConfig(@Validated @RequestBody SystemConfigs config) {
        systemConfigsService.addConfig(config);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改系统配置", description = "修改系统配置信息")
    public Result<Void> updateConfig(@Validated @RequestBody SystemConfigs config) {
        systemConfigsService.updateConfig(config);
        return Result.success("修改成功");
    }

    @PutMapping("/value")
    @Operation(summary = "更新配置值", description = "更新指定配置的值")
    public Result<Void> updateConfigValue(
            @Parameter(description = "配置键") @RequestParam String key,
            @Parameter(description = "配置值") @RequestParam String value) {
        systemConfigsService.updateConfigValue(key, value);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除系统配置", description = "删除指定系统配置")
    public Result<Void> deleteConfig(@Parameter(description = "配置ID") @PathVariable Integer id) {
        systemConfigsService.deleteConfig(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新系统配置状态", description = "更新系统配置的启用/禁用状态")
    public Result<Void> updateConfigStatus(
            @Parameter(description = "配置ID") @PathVariable Integer id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        systemConfigsService.updateConfigStatus(id, status);
        return Result.success("状态更新成功");
    }
}
