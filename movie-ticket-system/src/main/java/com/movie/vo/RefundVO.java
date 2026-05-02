package com.movie.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RefundVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long orderId;

    private Long userId;

    private String username;

    private String orderNo;

    private String reason;

    private Integer status;

    private BigDecimal refundAmount;

    private Long processorId;

    private String processorName;

    private LocalDateTime processedTime;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
