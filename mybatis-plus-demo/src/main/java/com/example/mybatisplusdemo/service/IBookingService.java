package com.example.mybatisplusdemo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mybatisplusdemo.model.domain.Booking;
import com.example.mybatisplusdemo.model.dto.BookingCreateDTO;
import java.util.List;

public interface IBookingService extends IService<Booking> {
    Booking createBooking(BookingCreateDTO dto, Long userId);
    void cancelBooking(Long bookingId, Long userId);
    List<Booking> listUserBookings(Long userId);
}