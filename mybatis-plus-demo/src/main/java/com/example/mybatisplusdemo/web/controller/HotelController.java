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

    // 酒店详情
    @GetMapping("/{hotelId}")
    public JsonResponse<Hotel> detail(@PathVariable Long hotelId) {
        Hotel hotel = hotelService.getById(hotelId);
        return JsonResponse.success(hotel);
    }

    // 新增酒店
    @PostMapping
    public JsonResponse<Boolean> add(@RequestBody Hotel hotel) {
        return JsonResponse.success(hotelService.save(hotel));
    }

    // 修改酒店
    @PutMapping
    public JsonResponse<Boolean> update(@RequestBody Hotel hotel) {
        return JsonResponse.success(hotelService.updateById(hotel));
    }

    // 删除酒店
    @DeleteMapping("/{hotelId}")
    public JsonResponse<Boolean> delete(@PathVariable Long hotelId) {
        return JsonResponse.success(hotelService.removeById(hotelId));
    }
}