package com.movie.vo;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "票房统计信息")
public class BoxOfficeStatsVO {

    @Schema(description = "日期")
    private String date;

    @Schema(description = "影片ID")
    private Long filmId;

    @Schema(description = "影片名称")
    private String filmTitle;

    @Schema(description = "订单数量")
    private Integer orderCount;

    @Schema(description = "票数")
    private Integer ticketCount;

    @Schema(description = "票房")
    private BigDecimal boxOffice;

    @Schema(description = "平均票价")
    private BigDecimal avgTicketPrice;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Long getFilmId() {
        return filmId;
    }

    public void setFilmId(Long filmId) {
        this.filmId = filmId;
    }

    public String getFilmTitle() {
        return filmTitle;
    }

    public void setFilmTitle(String filmTitle) {
        this.filmTitle = filmTitle;
    }

    public Integer getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(Integer orderCount) {
        this.orderCount = orderCount;
    }

    public Integer getTicketCount() {
        return ticketCount;
    }

    public void setTicketCount(Integer ticketCount) {
        this.ticketCount = ticketCount;
    }

    public BigDecimal getBoxOffice() {
        return boxOffice;
    }

    public void setBoxOffice(BigDecimal boxOffice) {
        this.boxOffice = boxOffice;
    }

    public BigDecimal getAvgTicketPrice() {
        return avgTicketPrice;
    }

    public void setAvgTicketPrice(BigDecimal avgTicketPrice) {
        this.avgTicketPrice = avgTicketPrice;
    }
}
