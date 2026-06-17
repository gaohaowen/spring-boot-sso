package com.example.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.result.Result;
import com.example.user.entity.User;
import com.example.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 * 
 * 提供用户的列表、详情、创建、编辑、删除接口
 * 
 * @author example
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     * 
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @param username 用户名（模糊查询）
     * @param nickname 昵称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping
    public Result<IPage<User>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) Integer status) {
        IPage<User> page = userService.pageUsers(pageNum, pageSize, username, nickname, status);
        return Result.success(page);
    }

    /**
     * 获取用户详情
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result<User> get(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 创建用户
     * 
     * @param user 用户信息
     * @return 创建后的用户
     */
    @PostMapping
    public Result<User> create(@RequestBody User user) {
        User createdUser = userService.createUser(user);
        return Result.success(createdUser, "用户创建成功");
    }

    /**
     * 更新用户
     * 
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新后的用户
     */
    @PutMapping("/{id}")
    public Result<User> update(@PathVariable Long id, @RequestBody User user) {
        User updatedUser = userService.updateUser(id, user);
        return Result.success(updatedUser, "用户更新成功");
    }

    /**
     * 删除用户
     * 
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success(null, "用户删除成功");
    }

    /**
     * 批量删除用户
     * 
     * @param ids 用户ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        userService.deleteUsers(ids);
        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新用户状态
     * 
     * @param id 用户ID
     * @param status 状态（0-禁用，1-正常）
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success(null, "状态更新成功");
    }

}