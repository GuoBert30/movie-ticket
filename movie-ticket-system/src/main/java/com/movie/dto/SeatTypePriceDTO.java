package com.movie.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class SeatTypePriceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer type;

    private String typeName;

    private BigDecimal priceMultiplier;

    private String description;
}
