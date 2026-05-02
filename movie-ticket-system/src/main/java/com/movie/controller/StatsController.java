package com.movie.controller;

import com.movie.common.Result;
import com.movie.service.StatsService;
import com.movie.vo.BoxOfficeStatsVO;
import com.movie.vo.CinemaBoxOfficeVO;
import com.movie.vo.DashboardStatsVO;
import com.movie.vo.FilmTypeStatsVO;
import com.movie.vo.HotFilmVO;
import com.movie.vo.OccupancyStatsVO;
import com.movie.vo.UserStatsVO;
import com.movie.vo.OrderTrendVO;
import com.movie.vo.RecentOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "统计管理", description = "统计相关接口")
@RestController
@RequestMapping("/v1/stats")
@Validated
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/dashboard")
    @Operation(summary = "获取仪表盘统计数据", description = "获取仪表盘所需的所有统计数据")
    public Result<DashboardStatsVO> getDashboardStats() {
        DashboardStatsVO stats = statsService.getDashboardStats();
        return Result.success(stats);
    }

    @GetMapping("/order-trend")
    @Operation(summary = "获取订单趋势", description = "获取指定天数的订单趋势数据")
    public Result<List<OrderTrendVO>> getOrderTrend(
            @Parameter(description = "天数，默认7天") @RequestParam(required = false) Integer days,
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<OrderTrendVO> trend;
        if (startDate != null && endDate != null) {
            trend = statsService.getOrderTrendByDateRange(startDate, endDate);
        } else {
            if (days == null) {
                days = 7;
            }
            trend = statsService.getOrderTrend(days);
        }
        return Result.success(trend);
    }

    @GetMapping("/cinema-rank")
    @Operation(summary = "获取影院票房排行", description = "获取影院票房排行榜")
    public Result<List<CinemaBoxOfficeVO>> getCinemaBoxOfficeRank(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "返回数量，默认5") @RequestParam(defaultValue = "5") Integer limit) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<CinemaBoxOfficeVO> rank = statsService.getCinemaBoxOfficeRank(startDate, endDate, limit);
        return Result.success(rank);
    }

    @GetMapping("/film-types")
    @Operation(summary = "获取影片类型统计", description = "获取各类型影片数量统计")
    public Result<List<FilmTypeStatsVO>> getFilmTypeStats() {
        List<FilmTypeStatsVO> stats = statsService.getFilmTypeStats();
        return Result.success(stats);
    }

    @GetMapping("/box-office")
    @Operation(summary = "获取票房统计", description = "根据日期范围和影片ID获取票房统计数据")
    public Result<List<BoxOfficeStatsVO>> getBoxOfficeStats(
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "影片ID") @RequestParam(required = false) Long filmId) {
        List<BoxOfficeStatsVO> stats = statsService.getBoxOfficeStats(startDate, endDate, filmId);
        return Result.success(stats);
    }

    @GetMapping("/occupancy")
    @Operation(summary = "获取上座率统计", description = "根据日期范围和影院ID获取上座率统计数据")
    public Result<List<OccupancyStatsVO>> getOccupancyStats(
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @Parameter(description = "影院ID") @RequestParam(required = false) Long cinemaId) {
        List<OccupancyStatsVO> stats = statsService.getOccupancyStats(startDate, endDate, cinemaId);
        return Result.success(stats);
    }

    @GetMapping("/users")
    @Operation(summary = "获取用户统计", description = "根据日期范围获取用户统计数据")
    public Result<List<UserStatsVO>> getUserStats(
            @Parameter(description = "开始日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<UserStatsVO> stats = statsService.getUserStats(startDate, endDate);
        return Result.success(stats);
    }

    @GetMapping("/recent-orders")
    @Operation(summary = "获取最近订单", description = "获取最近订单列表")
    public Result<List<RecentOrderVO>> getRecentOrders(
            @Parameter(description = "返回数量，默认5") @RequestParam(defaultValue = "5") Integer limit) {
        List<RecentOrderVO> orders = statsService.getRecentOrders(limit);
        return Result.success(orders);
    }

    @GetMapping("/hot-films")
    @Operation(summary = "获取热门影片", description = "获取热门影片排行榜")
    public Result<List<HotFilmVO>> getHotFilms(
            @Parameter(description = "返回数量，默认5") @RequestParam(defaultValue = "5") Integer limit) {
        List<HotFilmVO> films = statsService.getHotFilms(limit);
        return Result.success(films);
    }
}
