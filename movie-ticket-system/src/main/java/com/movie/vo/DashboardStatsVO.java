package com.movie.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "仪表盘统计数据")
public class DashboardStatsVO {

    @Schema(description = "影片总数")
    private Integer filmCount;

    @Schema(description = "影院总数")
    private Integer cinemaCount;

    @Schema(description = "订单总数")
    private Integer orderCount;

    @Schema(description = "用户总数")
    private Integer userCount;

    @Schema(description = "今日订单数")
    private Integer todayOrderCount;

    @Schema(description = "今日票房")
    private BigDecimal todayBoxOffice;

    @Schema(description = "本周订单数")
    private Integer weekOrderCount;

    @Schema(description = "本周票房")
    private BigDecimal weekBoxOffice;

    @Schema(description = "上月对比订单增长率")
    private BigDecimal orderGrowthRate;

    @Schema(description = "上月对比用户增长率")
    private BigDecimal userGrowthRate;

    public Integer getFilmCount() {
        return filmCount;
    }

    public void setFilmCount(Integer filmCount) {
        this.filmCount = filmCount;
    }

    public Integer getCinemaCount() {
        return cinemaCount;
    }

    public void setCinemaCount(Integer cinemaCount) {
        this.cinemaCount = cinemaCount;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public Integer getUserCount() {
        return userCount;
    }

    public void setUserCount(Integer userCount) {
        this.userCount = userCount;
    }

    public Integer getTodayOrderCount() {
        return todayOrderCount;
    }

    public void setTodayOrderCount(Integer todayOrderCount) {
        this.todayOrderCount = todayOrderCount;
    }

    public BigDecimal getTodayBoxOffice() {
        return todayBoxOffice;
    }

    public void setTodayBoxOffice(BigDecimal todayBoxOffice) {
        this.todayBoxOffice = todayBoxOffice;
    }

    public Integer getWeekOrderCount() {
        return weekOrderCount;
    }

    public void setWeekOrderCount(Integer weekOrderCount) {
        this.weekOrderCount = weekOrderCount;
    }

    public BigDecimal getWeekBoxOffice() {
        return weekBoxOffice;
    }

    public void setWeekBoxOffice(BigDecimal weekBoxOffice) {
        this.weekBoxOffice = weekBoxOffice;
    }

    public BigDecimal getOrderGrowthRate() {
        return orderGrowthRate;
    }

    public void setOrderGrowthRate(BigDecimal orderGrowthRate) {
        this.orderGrowthRate = orderGrowthRate;
    }

    public BigDecimal getUserGrowthRate() {
        return userGrowthRate;
    }

    public void setUserGrowthRate(BigDecimal userGrowthRate) {
        this.userGrowthRate = userGrowthRate;
    }
}
