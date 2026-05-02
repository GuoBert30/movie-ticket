package com.movie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("films")
public class Films implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String originalTitle;

    private String director;

    private String actors;

    private String type;

    private Integer duration;

    private LocalDate releaseDate;

    private String country;

    private String language;

    private String posterUrl;

    private String coverUrl;

    private String trailerUrl;

    private String description;

    private BigDecimal rating;

    private Integer playCount;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
