package com.example.mybatisplusdemo.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("hotel")
public class Hotel {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String description;
    private String coverImage;
    private BigDecimal score;
    private Integer starLevel;
    private String city;
    private String district;
    private String businessArea;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer isDeleted;
    @TableField("longitude")
    private BigDecimal longitude;
    @TableField("latitude")
    private BigDecimal latitude;
}