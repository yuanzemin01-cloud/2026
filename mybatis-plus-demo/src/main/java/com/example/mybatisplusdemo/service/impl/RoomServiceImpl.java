package com.example.mybatisplusdemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mybatisplusdemo.mapper.RoomMapper;
import com.example.mybatisplusdemo.model.domain.Room;
import com.example.mybatisplusdemo.service.IRoomService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RoomServiceImpl extends ServiceImpl<RoomMapper, Room> implements IRoomService {

    @Override
    public List<Room> listByHotelId(Long hotelId) {
        return list(new LambdaQueryWrapper<Room>()
                .eq(Room::getHotelId, hotelId)
                .eq(Room::getStatus, 1));
    }
}