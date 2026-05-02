package com.movie.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ScheduleSeatDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long hallId;

    private Integer rowNum;

    private Integer colNum;

    private String seatCode;

    private Integer type;

    private Integer status;

    private BigDecimal price;

    private Boolean isSelected;
}
