package com.example.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.exception.BusinessException;
import com.example.user.entity.User;
import com.example.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 用户服务类
 * 
 * 提供用户的 CRUD、分页、搜索等功能
 * 
 * @author example
 * @version 1.0.0
 */
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    /**
     * 分页查询用户列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param username 用户名（模糊查询）
     * @param nickname 昵称（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    public IPage<User> pageUsers(int pageNum, int pageSize, String username, String nickname, Integer status) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        // 用户名模糊查询
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username);
        }
        // 昵称模糊查询
        if (StringUtils.hasText(nickname)) {
            wrapper.like(User::getNickname, nickname);
        }
        // 状态查询
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        // 按创建时间降序排序
        wrapper.orderByDesc(User::getCreateTime);
        
        return this.page(page, wrapper);
    }

    /**
     * 根据ID获取用户详情
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    public User getUserById(Long id) {
        User user = this.getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }

    /**
     * 根据用户名获取用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    public User getUserByUsername(String username) {
        return this.lambdaQuery()
                .eq(User::getUsername, username)
                .one();
    }

    /**
     * 创建用户
     * 
     * @param user 用户信息
     * @return 创建后的用户
     */
    public User createUser(User user) {
        // 检查用户名是否已存在
        User existUser = this.getUserByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        this.save(user);
        return user;
    }

    /**
     * 更新用户
     * 
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新后的用户
     */
    public User updateUser(Long id, User user) {
        User existUser = this.getUserById(id);
        
        // 更新字段
        if (StringUtils.hasText(user.getNickname())) {
            existUser.setNickname(user.getNickname());
        }
        if (StringUtils.hasText(user.getEmail())) {
            existUser.setEmail(user.getEmail());
        }
        if (StringUtils.hasText(user.getPhone())) {
            existUser.setPhone(user.getPhone());
        }
        if (StringUtils.hasText(user.getAvatar())) {
            existUser.setAvatar(user.getAvatar());
        }
        if (user.getStatus() != null) {
            existUser.setStatus(user.getStatus());
        }
        
        this.updateById(existUser);
        return existUser;
    }

    /**
     * 删除用户
     * 
     * @param id 用户ID
     */
    public void deleteUser(Long id) {
        User user = this.getUserById(id);
        this.removeById(user.getId());
    }

    /**
     * 批量删除用户
     * 
     * @param ids 用户ID列表
     */
    public void deleteUsers(List<Long> ids) {
        this.removeByIds(ids);
    }

    /**
     * 更新用户状态
     * 
     * @param id 用户ID
     * @param status 状态
     */
    public void updateStatus(Long id, Integer status) {
        User user = this.getUserById(id);
        user.setStatus(status);
        this.updateById(user);
    }

}