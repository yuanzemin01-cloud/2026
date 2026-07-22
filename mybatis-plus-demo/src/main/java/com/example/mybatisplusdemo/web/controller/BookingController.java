package com.example.mybatisplusdemo.web.controller;

import com.example.mybatisplusdemo.common.JsonResponse;
import com.example.mybatisplusdemo.common.utls.SessionUtils;
import com.example.mybatisplusdemo.model.domain.Booking;
import com.example.mybatisplusdemo.model.domain.User;
import com.example.mybatisplusdemo.model.dto.BookingCreateDTO;
import com.example.mybatisplusdemo.service.IBookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/booking")
public class BookingController {

    @Autowired
    private IBookingService bookingService;

    // 创建预订
    @PostMapping
    public JsonResponse<Booking> create(@RequestBody BookingCreateDTO dto) {
        Long userId = SessionUtils.getCurrentUserInfo().getId();
        return JsonResponse.success(bookingService.createBooking(dto, userId));
    }

    // 取消预订
    @PutMapping("/cancel/{bookingId}")
    public JsonResponse<?> cancel(@PathVariable Long bookingId) {
        Long userId = SessionUtils.getCurrentUserInfo().getId();
        bookingService.cancelBooking(bookingId, userId);
        return JsonResponse.success();
    }

    // 我的预订列表
    @GetMapping("/my")
    public JsonResponse<List<Booking>> my(HttpServletRequest request) {
        // 1. 尝试从 Session 获取用户（你的 Session key 是 "sessionUser"）
        User user = (User) request.getSession().getAttribute("sessionUser");

        // 2. 如果为空，返回友好提示，不再报 500
        if (user == null) {
            return JsonResponse.failure("请先登录");
        }

        // 3. 正常返回订单列表
        return JsonResponse.success(bookingService.listUserBookings(user.getId()));
    }
}