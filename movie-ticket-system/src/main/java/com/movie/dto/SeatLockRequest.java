package com.movie.dto;

import lombok.Data;

import java.util.List;

@Data
public class SeatLockRequest {
    private Long scheduleId;
    private List<Long> seatIds;
}
