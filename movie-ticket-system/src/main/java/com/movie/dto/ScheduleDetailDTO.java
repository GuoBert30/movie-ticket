package com.movie.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScheduleDetailDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long cinemaId;

    private Long hallId;

    private Long filmId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;

    private BigDecimal price;

    private Integer bookedSeats;

    private Integer remainingSeats;

    private Integer totalSeats;

    private Integer status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updatedTime;

    private String filmTitle;

    private String filmPoster;

    private String cinemaName;

    private String cinemaAddress;

    private String hallName;

    private String hallType;
}
