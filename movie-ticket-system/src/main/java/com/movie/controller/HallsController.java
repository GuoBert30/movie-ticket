package com.movie.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.Result;
import com.movie.entity.Halls;
import com.movie.service.HallsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "影厅管理", description = "影厅相关接口")
@RestController
@RequestMapping("/v1/halls")
@Validated
public class HallsController {

    @Autowired
    private HallsService hallsService;

    @GetMapping
    @Operation(summary = "影厅列表查询", description = "查询影厅列表，支持分页和条件筛选")
    public Result<IPage<Halls>> getHallsList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "影院ID") @RequestParam(required = false) Long cinemaId,
            @Parameter(description = "影厅名称") @RequestParam(required = false) String name,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        Page<Halls> pageParam = new Page<>(page, size);
        IPage<Halls> hallsList = hallsService.getHallsList(pageParam, cinemaId, name, status);
        return Result.success(hallsList);
    }

    @GetMapping("/{id}")
    @Operation(summary = "影厅详情查询", description = "根据ID查询影厅详细信息")
    public Result<Halls> getHallById(@Parameter(description = "影厅ID") @PathVariable Long id) {
        Halls hall = hallsService.getHallById(id);
        if (hall == null) {
            return Result.error("影厅不存在");
        }
        return Result.success(hall);
    }

    @GetMapping("/cinema/{cinemaId}")
    @Operation(summary = "根据影院ID查询影厅列表", description = "查询指定影院的所有影厅")
    public Result<List<Halls>> getHallsByCinemaId(@Parameter(description = "影院ID") @PathVariable Long cinemaId) {
        List<Halls> hallsList = hallsService.getHallsByCinemaId(cinemaId);
        return Result.success(hallsList);
    }

    @PostMapping
    @Operation(summary = "添加影厅", description = "添加新影厅")
    public Result<Void> addHall(@Validated @RequestBody Halls hall) {
        hallsService.addHall(hall);
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "修改影厅", description = "修改影厅信息")
    public Result<Void> updateHall(@Validated @RequestBody Halls hall) {
        hallsService.updateHall(hall);
        return Result.success("修改成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除影厅", description = "删除指定影厅")
    public Result<Void> deleteHall(@Parameter(description = "影厅ID") @PathVariable Long id) {
        hallsService.deleteHall(id);
        return Result.success("删除成功");
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新影厅状态", description = "更新影厅的启用/停用状态")
    public Result<Void> updateHallStatus(
            @Parameter(description = "影厅ID") @PathVariable Long id,
            @Parameter(description = "状态") @RequestParam Integer status) {
        hallsService.updateHallStatus(id, status);
        return Result.success("状态更新成功");
    }

    @PostMapping("/{id}/seats/generate")
    @Operation(summary = "生成座位", description = "为指定影厅生成座位")
    public Result<Void> generateSeats(@Parameter(description = "影厅ID") @PathVariable Long id) {
        hallsService.generateSeats(id);
        return Result.success("座位生成成功");
    }

    @PostMapping("/{id}/seats/regenerate")
    @Operation(summary = "重新生成座位", description = "删除旧座位并重新生成，如果有已售座位则失败")
    public Result<Void> regenerateSeats(@Parameter(description = "影厅ID") @PathVariable Long id) {
        boolean success = hallsService.regenerateSeats(id);
        if (success) {
            return Result.success("座位重新生成成功");
        } else {
            return Result.error("该影厅已有已售座位，无法重新生成");
        }
    }

    @GetMapping("/{id}/seats/status")
    @Operation(summary = "检查座位状态", description = "检查影厅是否有已售座位")
    public Result<Boolean> checkSeatsStatus(@Parameter(description = "影厅ID") @PathVariable Long id) {
        boolean hasBooked = hallsService.hasBookedSeats(id);
        return Result.success(hasBooked);
    }
}
