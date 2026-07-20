package com.example.mybatisplusdemo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mybatisplusdemo.model.domain.Hotel;

public interface IHotelService extends IService<Hotel> {
    IPage<Hotel> pageHotels(int pageNum, int pageSize, String city, Integer starLevel, String keyword);
}
