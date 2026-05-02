package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.ScheduleDetailDTO;
import com.movie.dto.ScheduleListDTO;
import com.movie.entity.Schedules;
import com.movie.service.SchedulesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Tag(name = "排片管理", description = "排片相关接口")
@RestController
@RequestMapping("/v1/schedules")
@Validated
public class SchedulesController {

    @Autowired
    private SchedulesService schedulesService;

    @GetMapping
    @Operation(summary = "排片列表查询", description = "查询排片列表，支持分页和条件筛选")
    public Result<IPage<ScheduleListDTO>> getSchedulesList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "影院ID") @RequestParam(required = false) Long cinemaId,
            @Parameter(description = "影片ID") @RequestParam(required = false) Long filmId,
            @Parameter(description = "影厅ID") @RequestParam(required = false) Long hallId,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        Page<Schedules> pageParam = new Page<>(page, size);
        IPage<ScheduleListDTO> schedulesList = schedulesService.getSchedulesList(pageParam, cinemaId, filmId, hallId, status, date);
        return Result.success(schedulesList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "排片详情查询", description = "根据ID查询排片详细信息")
    public Result<ScheduleDetailDTO> getScheduleById(@Parameter(description = "排片ID") @PathVariable Long id) {
        ScheduleDetailDTO schedule = schedulesService.getScheduleDetail(id);
        if (schedule == null) {
            return Result.error("排片不存在");
        }
        return Result.success(schedule);
    }

    @GetMapping("/{id}/basic")
    @Operation(summary = "排片基本信息查询", description = "根据ID查询排片基本信息")
    public Result<Schedules> getScheduleBasicById(@Parameter(description = "排片ID") @PathVariable Long id) {
        Schedules schedule = schedulesService.getScheduleById(id);
        if (schedule == null) {
            return Result.error("排片不存在");
        }
        return Result.success(schedule);
    }

    @GetMapping("/film/{filmId}")
    @Operation(summary = "根据影片ID查询排片列表", description = "查询指定影片的所有排片")
    public Result<List<Schedules>> getSchedulesByFilmId(@Parameter(description = "影片ID") @PathVariable Long filmId) {
        List<Schedules> schedulesList = schedulesService.getSchedulesByFilmId(filmId);
        return Result.success(schedulesList);
    }

    @GetMapping("/cinema/{cinemaId}")
    @Operation(summary = "根据影院ID查询排片列表", description = "查询指定影院的所有排片")
    public Result<List<Schedules>> getSchedulesByCinemaId(@Parameter(description = "影院ID") @PathVariable Long cinemaId) {
        List<Schedules> schedulesList = schedulesService.getSchedulesByCinemaId(cinemaId);
        return Result.success(schedulesList);
    }

    @PostMapping
    @Operation(summary = "添加排片", description = "添加新排片")
    public Result<Void> addSchedule(@Validated @RequestBody Schedules schedule) {
        log.info("添加排片请求: cinemaId={}, hallId={}, filmId={}, startTime={}, endTime={}, price={}, remainingSeats={}",
                schedule.getCinemaId(), schedule.getHallId(), schedule.getFilmId(),
                schedule.getStartTime(), schedule.getEndTime(), schedule.getPrice(), schedule.getRemainingSeats());
        try {
            schedulesService.addSchedule(schedule);
            return Result.success("添加成功");
        } catch (Exception e) {
            log.error("添加排片失败: ", e);
            throw e;
        }
    }

    @PutMapping
    @Operation(summary = "修改排片", description = "修改排片信息")
    public Result<Void> updateSchedule(@Validated @RequestBody Schedules schedule) {
        schedulesService.updateSchedule(schedule);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除排片", description = "删除指定排片")
    public Result<Void> deleteSchedule(@Parameter(description = "排片ID") @PathVariable Long id) {
        schedulesService.deleteSchedule(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新排片状态", description = "更新排片的正常/取消状态")
    public Result<Void> updateScheduleStatus(
            @Parameter(description = "排片ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        schedulesService.updateScheduleStatus(id, status);
        return Result.success("状态更新成功");
    }
}
