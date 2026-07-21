package com.example.mybatisplusdemo.model.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class BookingCreateDTO {
    private Long roomId;
    private String hotelName;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer guestCount;
    private String contactName;
    private String contactPhone;
}