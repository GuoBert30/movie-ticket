package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Cinemas;
import com.movie.service.CinemasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "影院管理", description = "影院相关接口")
@RestController
@RequestMapping("/v1/cinemas")
@Validated
public class CinemasController {

    @Autowired
    private CinemasService cinemasService;

    @GetMapping
    @Operation(summary = "影院列表查询", description = "查询影院列表，支持分页和条件筛选")
    public Result<IPage<Cinemas>> getCinemasList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "影院名称") @RequestParam(required = false) String name,
            @Parameter(description = "城市") @RequestParam(required = false) String city,
            @Parameter(description = "区域") @RequestParam(required = false) String district,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<Cinemas> pageParam = new Page<>(page, size);
        IPage<Cinemas> cinemasList = cinemasService.getCinemasList(pageParam, name, city, district, status);
        return Result.success(cinemasList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "影院详情查询", description = "根据ID查询影院详细信息")
    public Result<Cinemas> getCinemaById(@Parameter(description = "影院ID") @PathVariable Long id) {
        Cinemas cinema = cinemasService.getCinemaById(id);
        if (cinema == null) {
            return Result.error("影院不存在");
        }
        return Result.success(cinema);
    }

    @PostMapping
    @Operation(summary = "添加影院", description = "添加新影院")
    public Result<Void> addCinema(@Validated @RequestBody Cinemas cinema) {
        cinemasService.addCinema(cinema);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改影院", description = "修改影院信息")
    public Result<Void> updateCinema(@Validated @RequestBody Cinemas cinema) {
        cinemasService.updateCinema(cinema);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除影院", description = "删除指定影院")
    public Result<Void> deleteCinema(@Parameter(description = "影院ID") @PathVariable Long id) {
        cinemasService.deleteCinema(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新影院状态", description = "更新影院的营业/关闭状态")
    public Result<Void> updateCinemaStatus(
            @Parameter(description = "影院ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        cinemasService.updateCinemaStatus(id, status);
        return Result.success("状态更新成功");
    }

    @GetMapping("/cities")
    @Operation(summary = "获取所有城市列表", description = "获取所有有影院的城市列表")
    public Result<List<String>> getAllCities() {
        List<String> cities = cinemasService.getAllCities();
        return Result.success(cities);
    }

    @GetMapping("/districts")
    @Operation(summary = "获取城市下的区域列表", description = "根据城市获取该城市下的所有区域")
    public Result<List<String>> getDistrictsByCity(
            @Parameter(description = "城市名称") @RequestParam String city) {
        List<String> districts = cinemasService.getDistrictsByCity(city);
        return Result.success(districts);
    }
}
