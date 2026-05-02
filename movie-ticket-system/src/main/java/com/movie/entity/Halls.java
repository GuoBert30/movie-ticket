package com.movie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("halls")
public class Halls implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cinemaId;

    private String name;

    private Integer totalSeats;

    private Integer rowCount;

    private Integer colCount;

    private String layoutConfig;

    private String facilities;

    private String type;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
