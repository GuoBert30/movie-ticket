package com.movie.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RecentOrderVO {
    private Long id;
    private String orderNo;
    private String filmName;
    private String cinemaName;
    private String hallName;
    private LocalDateTime startTime;
    private BigDecimal paymentAmount;
    private Integer status;
    private String seatCode;
    private LocalDateTime paymentTime;
    private String username;
}
