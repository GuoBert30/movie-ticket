package com.movie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("seats")
public class Seats implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long hallId;

    private Integer rowNum;

    private Integer colNum;

    private String seatCode;

    private Integer type;

    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
