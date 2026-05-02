package com.movie.controller;

import com.movie.common.Result;
import com.movie.entity.Banners;
import com.movie.service.BannersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "轮播图管理", description = "轮播图相关接口")
@RestController
@RequestMapping("/v1/banners")
@Validated
public class BannersController {

    @Autowired
    private BannersService bannersService;

    @GetMapping("/active")
    @Operation(summary = "获取启用的轮播图", description = "获取所有启用状态的轮播图列表，按排序字段排序")
    public Result<List<Banners>> getActiveBanners() {
        List<Banners> banners = bannersService.getActiveBanners();
        return Result.success(banners);
    }

    @GetMapping
    @Operation(summary = "获取所有轮播图", description = "获取所有轮播图列表（管理端使用）")
    public Result<List<Banners>> getAllBanners() {
        List<Banners> banners = bannersService.getAllBanners();
        return Result.success(banners);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取轮播图详情", description = "根据ID获取轮播图详细信息")
    public Result<Banners> getBannerById(@Parameter(description = "轮播图ID") @PathVariable Long id) {
        Banners banner = bannersService.getBannerById(id);
        if (banner == null) {
            return Result.error("轮播图不存在");
        }
        return Result.success(banner);
    }

    @PostMapping
    @Operation(summary = "添加轮播图", description = "添加新轮播图")
    public Result<Void> addBanner(@Validated @RequestBody Banners banner) {
        bannersService.addBanner(banner);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改轮播图", description = "修改轮播图信息")
    public Result<Void> updateBanner(@Validated @RequestBody Banners banner) {
        bannersService.updateBanner(banner);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除轮播图", description = "删除指定轮播图")
    public Result<Void> deleteBanner(@Parameter(description = "轮播图ID") @PathVariable Long id) {
        bannersService.deleteBanner(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新轮播图状态", description = "启用/禁用轮播图")
    public Result<Void> updateBannerStatus(
            @Parameter(description = "轮播图ID") @PathVariable Long id,
            @Parameter(description = "状态：1-启用，0-禁用") @RequestParam Integer status) {
        bannersService.updateBannerStatus(id, status);
        return Result.success("状态更新成功");
    }

    @PutMapping("/{id}/sort")
    @Operation(summary = "更新轮播图排序", description = "更新轮播图的排序值")
    public Result<Void> updateBannerSort(
            @Parameter(description = "轮播图ID") @PathVariable Long id,
            @Parameter(description = "排序值") @RequestParam Integer sort) {
        bannersService.updateBannerSort(id, sort);
        return Result.success("排序更新成功");
    }
}
