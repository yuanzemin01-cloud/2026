package com.example.mybatisplusdemo.web.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mybatisplusdemo.common.utls.SessionUtils;
import com.example.mybatisplusdemo.model.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.RequestMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.mybatisplusdemo.common.JsonResponse;
import com.example.mybatisplusdemo.service.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;


/**
 *
 *  前端控制器
 *
 *
 * @author lxp
 * @since 2025-06-17
 * @version v1.0
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final Logger logger = LoggerFactory.getLogger( UserController.class );

    @Autowired
    private IUserService userService;

    // ==================== 原生API 5个：增删改查+分页 ====================

    /**
     * 原生API 1：新增用户
     */
    @PostMapping
    public JsonResponse<Boolean> addUser(@RequestBody User user) {
        return JsonResponse.success(userService.save(user));
    }

    /**
     * 原生API 2：根据ID删除
     */
    @DeleteMapping("/{id}")
    public JsonResponse<Boolean> deleteUser(@PathVariable Long id) {
        return JsonResponse.success(userService.removeById(id));
    }

    /**
     * 原生API 3：根据ID修改
     */
    @PutMapping
    public JsonResponse<Boolean> updateUser(@RequestBody User user) {
        return JsonResponse.success(userService.updateById(user));
    }

    /**
     * 原生API 4：根据ID查询
     */
    @GetMapping("/{id}")
    public JsonResponse<User> getById(@PathVariable("id") Long id) throws Exception {
        User user = userService.getById(id);
        return JsonResponse.success(user);
    }

    /**
     * 原生API 5：分页查询
     */
    @GetMapping("/page")
    public JsonResponse<IPage<User>> page(@RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "10") int pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        return JsonResponse.success(userService.page(page));
    }

    // ==================== 自定义SQL 4条 ====================

    /**
     * 自定义1：按用户名模糊查询
     */
    @GetMapping("/search")
    public JsonResponse<List<User>> selectByLoginName(@RequestParam String loginName) {
        return JsonResponse.success(userService.selectByLoginName(loginName));
    }

    /**
     * 自定义2：按ID批量查询
     */
    @GetMapping("/batch")
    public JsonResponse<List<User>> selectByIds(@RequestParam List<Long> ids) {
        return JsonResponse.success(userService.selectByIds(ids));
    }

    /**
     * 自定义3：根据ID更新备注
     */
    @PutMapping("/remark")
    public JsonResponse<Boolean> updateRemark(@RequestParam Long id, @RequestParam String remark) {
        return JsonResponse.success(userService.updateRemarkById(id, remark));
    }

    /**
     * 自定义4：自定义分页查询（按用户名关键字分页）
     */
    @GetMapping("/page/condition")
    public JsonResponse<IPage<User>> pageByCondition(@RequestParam(defaultValue = "1") int pageNum,
                                                     @RequestParam(defaultValue = "10") int pageSize,
                                                     @RequestParam(required = false) String loginName) {
        return JsonResponse.success(userService.selectPageByCondition(pageNum, pageSize, loginName));
    }

    // ==================== 关联查询 ====================

    /**
     * 1对1关联查询：用户 + 用户详情
     */
    @GetMapping("/{id}/info")
    public JsonResponse<User> getUserWithInfo(@PathVariable Long id) {
        return JsonResponse.success(userService.selectUserWithInfoById(id));
    }

    /**
     * 1对多关联查询：用户 + 所有订单
     */
    @GetMapping("/{id}/orders")
    public JsonResponse<User> getUserWithOrders(@PathVariable Long id) {
        return JsonResponse.success(userService.selectUserWithOrdersById(id));
    }

    /**
     * 登录（POST请求）
     */
    @PostMapping("/login")
    public JsonResponse<User> login(
            @RequestParam String loginName,
            @RequestParam String password,
            HttpServletRequest request) {
        User user = userService.login(loginName, password);
        if (user == null) {
            return JsonResponse.failure("用户名或密码错误");
        }
        // ✅ 关键：登录成功后写入 Session
        request.getSession().setAttribute("sessionUser", user);
        return JsonResponse.success(user);
    }
}

