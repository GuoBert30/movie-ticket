package com.movie.dto;

import lombok.Data;

@Data
public class CreateRefundRequest {
    private Long orderId;
    private Long userId;
    private String reason;
}
