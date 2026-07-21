package com.example.mybatisplusdemo.model.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("booking")
public class Booking {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long hotelId;
    private Long roomId;
    private String hotelName;
    private String roomName;
    private String roomType;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer days;
    private Integer guestCount;
    private BigDecimal totalPrice;
    private BigDecimal discountPrice;
    private BigDecimal payAmount;
    private Integer payStatus;
    private Integer orderStatus;
    private String contactName;
    private String contactPhone;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
}