package com.movie.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderRequest {
    private Long userId;
    private Long scheduleId;
    private List<Long> seatIds;
    private BigDecimal paymentAmount;
}
