package com.example.mybatisplusdemo.web.controller;

import com.example.mybatisplusdemo.common.JsonResponse;
import com.example.mybatisplusdemo.model.domain.Room;
import com.example.mybatisplusdemo.service.IRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Autowired
    private IRoomService roomService;

    // 根据酒店ID查询可用房间列表
    @GetMapping("/hotel/{hotelId}")
    public JsonResponse<List<Room>> listByHotel(@PathVariable Long hotelId) {
        return JsonResponse.success(roomService.listByHotelId(hotelId));
    }
}