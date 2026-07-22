package com.example.mybatisplusdemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mybatisplusdemo.mapper.HotelMapper;
import com.example.mybatisplusdemo.model.domain.Hotel;
import com.example.mybatisplusdemo.service.IHotelService;
import org.springframework.stereotype.Service;

@Service
public class HotelServiceImpl extends ServiceImpl<HotelMapper, Hotel> implements IHotelService {

    @Override
    public IPage<Hotel> pageHotels(int pageNum, int pageSize, String city, Integer starLevel, String keyword) {
        Page<Hotel> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Hotel> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(city != null && !city.trim().isEmpty(), Hotel::getCity, city)
                .eq(starLevel != null, Hotel::getStarLevel, starLevel)
                .and(keyword != null && !keyword.trim().isEmpty(), w -> w
                        .like(Hotel::getName, keyword)
                        .or()
                        .like(Hotel::getAddress, keyword)
                        .or()
                        .like(Hotel::getCity, keyword)
                )
                .eq(Hotel::getStatus, 1)
                .orderByDesc(Hotel::getScore);

        return this.page(page, wrapper);
    }
}