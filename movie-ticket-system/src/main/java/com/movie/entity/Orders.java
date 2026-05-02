package com.movie.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private Long scheduleId;

    private BigDecimal totalAmount;

    private BigDecimal paymentAmount;

    private BigDecimal discountAmount;

    private Integer status;

    private String paymentMethod;

    private LocalDateTime paymentTime;

    private LocalDateTime expireTime;

    private String ticketQrCode;

    private Integer refundable;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
