package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.dto.ScheduleSeatDTO;
import com.movie.dto.SeatLockRequest;
import com.movie.dto.SeatTypePriceDTO;
import com.movie.entity.Seats;
import com.movie.service.SeatsService;
import com.movie.service.impl.SeatsServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Tag(name = "座位管理", description = "座位相关接口")
@RestController
@RequestMapping("/v1/seats")
@Validated
public class SeatsController {

    @Autowired
    private SeatsService seatsService;

    @GetMapping
    @Operation(summary = "座位列表查询", description = "查询座位列表，支持分页和条件筛选")
    public Result<IPage<Seats>> getSeatsList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "影厅ID") @RequestParam(required = false) Long hallId,
            @Parameter(description = "座位类型") @RequestParam(required = false) Integer type,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<Seats> pageParam = new Page<>(page, size);
        IPage<Seats> seatsList = seatsService.getSeatsList(pageParam, hallId, type, status);
        return Result.success(seatsList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "座位详情查询", description = "根据ID查询座位详细信息")
    public Result<Seats> getSeatById(@Parameter(description = "座位ID") @PathVariable Long id) {
        Seats seat = seatsService.getSeatById(id);
        if (seat == null) {
            return Result.error("座位不存在");
        }
        return Result.success(seat);
    }

    @GetMapping("/hall/{hallId}")
    @Operation(summary = "根据影厅ID查询座位列表", description = "查询指定影厅的所有座位")
    public Result<List<Seats>> getSeatsByHallId(@Parameter(description = "影厅ID") @PathVariable Long hallId) {
        List<Seats> seatsList = seatsService.getSeatsByHallId(hallId);
        return Result.success(seatsList);
    }

    @GetMapping("/schedule/{scheduleId}")
    @Operation(summary = "获取场次座位状态", description = "获取指定场次的所有座位及其状态，包含票价信息")
    public Result<List<ScheduleSeatDTO>> getScheduleSeats(
            @Parameter(description = "场次ID") @PathVariable Long scheduleId) {
        List<ScheduleSeatDTO> seats = seatsService.getScheduleSeats(scheduleId);
        return Result.success(seats);
    }

    @GetMapping("/types")
    @Operation(summary = "获取座位类型配置", description = "获取所有座位类型及其价格系数")
    public Result<List<SeatTypePriceDTO>> getSeatTypes() {
        Map<Integer, BigDecimal> multipliers = SeatsServiceImpl.getSeatTypeMultipliers();
        Map<Integer, String> names = SeatsServiceImpl.getSeatTypeNames();
        
        List<SeatTypePriceDTO> types = new ArrayList<>();
        for (Map.Entry<Integer, BigDecimal> entry : multipliers.entrySet()) {
            SeatTypePriceDTO dto = new SeatTypePriceDTO();
            dto.setType(entry.getKey());
            dto.setTypeName(names.get(entry.getKey()));
            dto.setPriceMultiplier(entry.getValue());
            dto.setDescription(getSeatTypeDescription(entry.getKey()));
            types.add(dto);
        }
        return Result.success(types);
    }

    private String getSeatTypeDescription(Integer type) {
        switch (type) {
            case 1:
                return "标准座位，舒适观影体验";
            case 2:
                return "双人座位，适合情侣观影";
            case 3:
                return "豪华座位，尊享VIP服务";
            default:
                return "";
        }
    }

    @PostMapping
    @Operation(summary = "添加座位", description = "添加新座位")
    public Result<Void> addSeat(@Validated @RequestBody Seats seat) {
        seatsService.addSeat(seat);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改座位", description = "修改座位信息")
    public Result<Void> updateSeat(@Validated @RequestBody Seats seat) {
        seatsService.updateSeat(seat);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除座位", description = "删除指定座位")
    public Result<Void> deleteSeat(@Parameter(description = "座位ID") @PathVariable Long id) {
        seatsService.deleteSeat(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新座位状态", description = "更新座位的正常/损坏状态")
    public Result<Void> updateSeatStatus(
            @Parameter(description = "座位ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        seatsService.updateSeatStatus(id, status);
        return Result.success("状态更新成功");
    }

    @PostMapping("/lock")
    @Operation(summary = "锁定座位", description = "锁定指定座位用于购票")
    public Result<Void> lockSeats(@Validated @RequestBody SeatLockRequest request) {
        if (!seatsService.checkSeatsAvailable(request.getSeatIds())) {
            return Result.error("部分座位已被占用");
        }
        seatsService.lockSeats(request.getSeatIds());
        return Result.success("座位锁定成功");
    }

    @PostMapping("/unlock")
    @Operation(summary = "解锁座位", description = "解锁已锁定的座位")
    public Result<Void> unlockSeats(@Validated @RequestBody SeatLockRequest request) {
        seatsService.unlockSeats(request.getSeatIds());
        return Result.success("座位解锁成功");
    }

    @PostMapping("/lock-schedule")
    @Operation(summary = "锁定场次座位", description = "锁定指定场次的座位，带并发检测")
    public Result<Void> lockScheduleSeats(@Validated @RequestBody SeatLockRequest request) {
        if (request.getScheduleId() == null) {
            return Result.error("场次ID不能为空");
        }
        boolean success = seatsService.lockSeatsWithOptimisticLock(request.getSeatIds(), request.getScheduleId());
        if (!success) {
            return Result.error("部分座位已被占用或不可用，请刷新后重试");
        }
        return Result.success("座位锁定成功");
    }
}
