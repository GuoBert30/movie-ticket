package com.movie.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SeatStatusMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long scheduleId;

    private String type;

    private List<Long> seatIds;

    private Integer status;

    private String message;

    private Long timestamp;

    public static SeatStatusMessage seatsLocked(Long scheduleId, List<Long> seatIds) {
        return new SeatStatusMessage(
                scheduleId,
                "SEATS_LOCKED",
                seatIds,
                2,
                "座位已被锁定",
                System.currentTimeMillis()
        );
    }

    public static SeatStatusMessage seatsUnlocked(Long scheduleId, List<Long> seatIds) {
        return new SeatStatusMessage(
                scheduleId,
                "SEATS_UNLOCKED",
                seatIds,
                1,
                "座位已释放",
                System.currentTimeMillis()
        );
    }

    public static SeatStatusMessage seatsSold(Long scheduleId, List<Long> seatIds) {
        return new SeatStatusMessage(
                scheduleId,
                "SEATS_SOLD",
                seatIds,
                3,
                "座位已售出",
                System.currentTimeMillis()
        );
    }
}
