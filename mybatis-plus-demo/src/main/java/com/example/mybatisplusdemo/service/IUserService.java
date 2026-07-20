package com.example.mybatisplusdemo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatisplusdemo.model.domain.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lxp
 * @since 2025-06-17
 */
public interface IUserService extends IService<User> {

    // 自定义1：按用户名模糊查询
    List<User> selectByLoginName(String loginName);

    // 自定义2：按ID批量查询
    List<User> selectByIds(List<Long> ids);

    // 自定义3：根据ID更新备注
    boolean updateRemarkById(Long id, String remark);

    // 自定义4：自定义分页查询
    IPage<User> selectPageByCondition(int pageNum, int pageSize, String loginName);

    // 1对1关联查询
    User selectUserWithInfoById(Long id);

    // 1对多关联查询
    User selectUserWithOrdersById(Long id);

    // 登录
    User login(String loginName, String password);

}
