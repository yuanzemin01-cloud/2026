// RoomMapper.java
package com.example.mybatisplusdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mybatisplusdemo.model.domain.Room;
import org.apache.ibatis.annotations.Select;

public interface RoomMapper extends BaseMapper<Room> {
    // 行锁查询，用于预订时防止超卖
    @Select("SELECT * FROM room WHERE id = #{roomId} FOR UPDATE")
    Room selectByIdForUpdate(Long roomId);
}