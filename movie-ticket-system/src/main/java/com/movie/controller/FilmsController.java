package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Films;
import com.movie.service.FilmsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "影片管理", description = "影片相关接口")
@RestController
@RequestMapping("/v1/films")
@Validated
public class FilmsController {

    @Autowired
    private FilmsService filmsService;

    @GetMapping
    @Operation(summary = "影片列表查询", description = "查询影片列表，支持分页和条件筛选")
    public Result<IPage<Films>> getFilmsList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "影片名称") @RequestParam(required = false) String title,
            @Parameter(description = "影片类型") @RequestParam(required = false) String type,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "上映年份") @RequestParam(required = false) Integer year,
            @Parameter(description = "国家/地区") @RequestParam(required = false) String country) {
        Page<Films> pageParam = new Page<>(page, size);
        IPage<Films> filmsList = filmsService.getFilmsList(pageParam, title, type, status, year, country);
        return Result.success(filmsList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "影片详情查询", description = "根据ID查询影片详细信息")
    public Result<Films> getFilmById(@Parameter(description = "影片ID") @PathVariable Long id) {
        Films film = filmsService.getFilmById(id);
        if (film == null) {
            return Result.error("影片不存在");
        }
        return Result.success(film);
    }

    @PostMapping
    @Operation(summary = "添加影片", description = "添加新影片")
    public Result<Void> addFilm(@Validated @RequestBody Films film) {
        filmsService.addFilm(film);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改影片", description = "修改影片信息")
    public Result<Void> updateFilm(@Validated @RequestBody Films film) {
        filmsService.updateFilm(film);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除影片", description = "删除指定影片")
    public Result<Void> deleteFilm(@Parameter(description = "影片ID") @PathVariable Long id) {
        filmsService.deleteFilm(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新影片状态", description = "更新影片的上架/下架状态")
    public Result<Void> updateFilmStatus(
            @Parameter(description = "影片ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        filmsService.updateFilmStatus(id, status);
        return Result.success("状态更新成功");
    }
}
