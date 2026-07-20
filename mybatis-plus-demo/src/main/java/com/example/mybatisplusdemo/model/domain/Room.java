
package com.example.mybatisplusdemo.model.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room {
    private Long id;
    private Long hotelId;
    private String roomNo;
    private String roomType;
    private String roomName;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer bedCount;
    private Integer guestCount;
    private Integer roomArea;
    private String floor;
    private String facilities;
    private Integer status;
    private Integer totalCount;
    private Integer availableCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
}