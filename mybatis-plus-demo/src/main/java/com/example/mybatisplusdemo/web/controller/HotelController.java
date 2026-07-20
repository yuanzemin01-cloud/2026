package com.example.mybatisplusdemo.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mybatisplusdemo.common.JsonResponse;
import com.example.mybatisplusdemo.model.domain.Hotel;
import com.example.mybatisplusdemo.service.IHotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {

    @Autowired
    private IHotelService hotelService;

    // 分页+条件查询酒店列表
    @GetMapping("/list")
    public JsonResponse<IPage<Hotel>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Integer starLevel,
            @RequestParam(required = false) String keyword) {
        IPage<Hotel> page = hotelService.pageHotels(pageNum, pageSize, city, starLevel, keyword);
        return JsonResponse.success(page);
    }

    // 酒店详情（含房型列表 - 先返回酒店信息，房型接口后续再联调）
    @GetMapping("/{hotelId}")
    public JsonResponse<Hotel> detail(@PathVariable Long hotelId) {
        Hotel hotel = hotelService.getById(hotelId);

        return JsonResponse.success(hotel);
    }
}
