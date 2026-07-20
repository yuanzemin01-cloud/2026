package com.example.mybatisplusdemo.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatisplusdemo.model.domain.User;
import com.example.mybatisplusdemo.mapper.UserMapper;
import com.example.mybatisplusdemo.service.IUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author lxp
 * @since 2025-06-17
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public List<User> selectByLoginName(String loginName) {
        return baseMapper.selectByLoginName(loginName);
    }

    @Override
    public List<User> selectByIds(List<Long> ids) {
        return baseMapper.selectByIds(ids);
    }

    @Override
    public boolean updateRemarkById(Long id, String remark) {
        return baseMapper.updateRemarkById(id, remark) > 0;
    }

    @Override
    public IPage<User> selectPageByCondition(int pageNum, int pageSize, String loginName) {
        Page<User> page = new Page<>(pageNum, pageSize);
        return baseMapper.selectPageByCondition(page, loginName);
    }

    @Override
    public User selectUserWithInfoById(Long id) {
        return baseMapper.selectUserWithInfoById(id);
    }

    @Override
    public User selectUserWithOrdersById(Long id) {
        return baseMapper.selectUserWithOrdersById(id);
    }

    @Override
    public User login(String loginName, String password) {
        return lambdaQuery()
                .eq(User::getLoginName, loginName)
                .eq(User::getPassword, password)
                .one();
    }

}
