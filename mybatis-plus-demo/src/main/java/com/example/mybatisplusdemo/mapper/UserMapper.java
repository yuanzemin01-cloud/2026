package com.example.mybatisplusdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatisplusdemo.model.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author lxp
 * @since 2025-06-17
 */
public interface UserMapper extends BaseMapper<User> {

    // 自定义1：按用户名模糊查询
    List<User> selectByLoginName(@Param("loginName") String loginName);

    // 自定义2：按ID批量查询
    List<User> selectByIds(@Param("ids") List<Long> ids);

    // 自定义3：根据ID更新备注
    int updateRemarkById(@Param("id") Long id, @Param("remark") String remark);

    // 自定义4：自定义分页查询（按用户名关键字分页）
    IPage<User> selectPageByCondition(Page<User> page, @Param("loginName") String loginName);

    // 1对1关联查询：查询用户+用户详情
    User selectUserWithInfoById(@Param("id") Long id);

    // 1对多关联查询：查询用户+所有订单
    User selectUserWithOrdersById(@Param("id") Long id);

}
