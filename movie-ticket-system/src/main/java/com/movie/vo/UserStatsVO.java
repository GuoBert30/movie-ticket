package com.movie.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "用户统计信息")
public class UserStatsVO {

    @Schema(description = "日期")
    private String date;

    @Schema(description = "新增用户数")
    private Integer newUsers;

    @Schema(description = "活跃用户数")
    private Integer activeUsers;

    @Schema(description = "总用户数")
    private Integer totalUsers;

    @Schema(description = "下单用户数")
    private Integer orderUsers;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getNewUsers() {
        return newUsers;
    }

    public void setNewUsers(Integer newUsers) {
        this.newUsers = newUsers;
    }

    public Integer getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(Integer activeUsers) {
        this.activeUsers = activeUsers;
    }

    public Integer getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(Integer totalUsers) {
        this.totalUsers = totalUsers;
    }

    public Integer getOrderUsers() {
        return orderUsers;
    }

    public void setOrderUsers(Integer orderUsers) {
        this.orderUsers = orderUsers;
    }
}
