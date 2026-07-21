package com.example.mybatisplusdemo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mybatisplusdemo.model.domain.Room;
import java.util.List;

public interface IRoomService extends IService<Room> {
    List<Room> listByHotelId(Long hotelId);
}