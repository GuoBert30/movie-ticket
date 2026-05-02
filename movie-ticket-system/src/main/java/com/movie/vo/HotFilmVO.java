package com.movie.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class HotFilmVO {
    private Long id;
    private String title;
    private String posterUrl;
    private BigDecimal rating;
    private Integer orderCount;
    private BigDecimal boxOffice;
    private Integer rank;
}
