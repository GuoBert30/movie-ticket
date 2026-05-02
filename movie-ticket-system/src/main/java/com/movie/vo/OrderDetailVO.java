package com.movie.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDetailVO {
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

    private String username;
    private String nickname;
    private String phone;
    private String avatar;

    private String filmTitle;
    private String filmType;
    private Integer filmDuration;
    private BigDecimal filmRating;
    private String filmDescription;
    private String posterUrl;

    private String cinemaName;
    private String hallName;
    private String cinemaAddress;
    private String cinemaPhone;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal unitPrice;
    private Integer seatCount;
    private String seats;
}
