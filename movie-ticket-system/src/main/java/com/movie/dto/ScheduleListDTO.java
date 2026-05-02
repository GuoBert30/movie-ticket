package com.movie.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ScheduleListDTO implements Serializable {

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

    private String filmTitle;
    
    private String filmPoster;
    
    private String filmType;
    
    private Integer filmDuration;
    
    private String filmDirector;
    
    private String filmActors;
    
    private BigDecimal filmRating;

    private String cinemaName;

    private String hallName;
    
    private String hallType;
}
