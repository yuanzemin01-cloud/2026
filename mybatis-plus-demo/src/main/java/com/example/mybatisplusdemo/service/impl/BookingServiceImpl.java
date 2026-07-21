package com.example.mybatisplusdemo.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mybatisplusdemo.mapper.BookingMapper;
import com.example.mybatisplusdemo.mapper.RoomMapper;
import com.example.mybatisplusdemo.model.domain.Booking;
import com.example.mybatisplusdemo.model.domain.Room;
import com.example.mybatisplusdemo.model.dto.BookingCreateDTO;
import com.example.mybatisplusdemo.service.IBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingServiceImpl extends ServiceImpl<BookingMapper, Booking> implements IBookingService {

    @Autowired
    private RoomMapper roomMapper;

    @Override
    @Transactional
    public Booking createBooking(BookingCreateDTO dto, Long userId) {
        // 日期校验
        if (!dto.getCheckInDate().isBefore(dto.getCheckOutDate())) {
            throw new RuntimeException("入住日期必须早于离店日期");
        }

        // 锁房，防止超卖
        Room room = roomMapper.selectByIdForUpdate(dto.getRoomId());
        if (room == null || room.getStatus() == 0 || room.getAvailableCount() <= 0) {
            throw new RuntimeException("该房型已售罄或下架");
        }

        // 扣减库存
        room.setAvailableCount(room.getAvailableCount() - 1);
        roomMapper.updateById(room);

        // 计算天数
        long days = dto.getCheckInDate().until(dto.getCheckOutDate()).getDays();
        if (days <= 0) days = 1;

        // 构建订单
        Booking booking = new Booking();
        booking.setOrderNo(IdUtil.getSnowflakeNextIdStr());
        booking.setUserId(userId);
        booking.setHotelId(room.getHotelId());
        booking.setRoomId(room.getId());
        booking.setHotelName(dto.getHotelName());
        booking.setRoomName(room.getRoomName());
        booking.setRoomType(room.getRoomType());
        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setDays((int) days);
        booking.setGuestCount(dto.getGuestCount());
        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(days));
        booking.setTotalPrice(totalPrice);
        booking.setPayAmount(totalPrice);
        booking.setPayStatus(0);
        booking.setOrderStatus(1);
        booking.setContactName(dto.getContactName());
        booking.setContactPhone(dto.getContactPhone());

        save(booking);
        return booking;
    }

    @Override
    @Transactional
    public void cancelBooking(Long bookingId, Long userId) {
        Booking booking = getById(bookingId);
        if (booking == null || !booking.getUserId().equals(userId)) {
            throw new RuntimeException("订单不存在或无权操作");
        }
        if (booking.getOrderStatus() != 1 && booking.getOrderStatus() != 2) {
            throw new RuntimeException("当前状态不可取消");
        }

        // 恢复库存
        Room room = roomMapper.selectByIdForUpdate(booking.getRoomId());
        room.setAvailableCount(room.getAvailableCount() + 1);
        roomMapper.updateById(room);

        booking.setOrderStatus(3);
        updateById(booking);
    }

    @Override
    public List<Booking> listUserBookings(Long userId) {
        return list(new LambdaQueryWrapper<Booking>()
                .eq(Booking::getUserId, userId)
                .orderByDesc(Booking::getCreateTime));
    }
}