package com.example.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.exception.BusinessException;
import com.example.user.entity.Role;
import com.example.user.mapper.RoleMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 角色服务类
 * 
 * 提供角色的 CRUD、分页、搜索等功能
 * 
 * @author example
 * @version 1.0.0
 */
@Service
public class RoleService extends ServiceImpl<RoleMapper, Role> {

    /**
     * 分页查询角色列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param roleName 角色名称（模糊查询）
     * @param roleCode 角色编码（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    public IPage<Role> pageRoles(int pageNum, int pageSize, String roleName, String roleCode, Integer status) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        
        // 角色名称模糊查询
        if (StringUtils.hasText(roleName)) {
            wrapper.like(Role::getRoleName, roleName);
        }
        // 角色编码模糊查询
        if (StringUtils.hasText(roleCode)) {
            wrapper.like(Role::getRoleCode, roleCode);
        }
        // 状态查询
        if (status != null) {
            wrapper.eq(Role::getStatus, status);
        }
        // 按创建时间降序排序
        wrapper.orderByDesc(Role::getCreateTime);
        
        return this.page(page, wrapper);
    }

    /**
     * 获取所有启用的角色
     * 
     * @return 角色列表
     */
    public List<Role> listEnabledRoles() {
        return this.lambdaQuery()
                .eq(Role::getStatus, 1)
                .orderByAsc(Role::getCreateTime)
                .list();
    }

    /**
     * 根据ID获取角色详情
     * 
     * @param id 角色ID
     * @return 角色信息
     */
    public Role getRoleById(Long id) {
        Role role = this.getById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        return role;
    }

    /**
     * 根据角色编码获取角色
     * 
     * @param roleCode 角色编码
     * @return 角色信息
     */
    public Role getRoleByCode(String roleCode) {
        return this.lambdaQuery()
                .eq(Role::getRoleCode, roleCode)
                .one();
    }

    /**
     * 创建角色
     * 
     * @param role 角色信息
     * @return 创建后的角色
     */
    public Role createRole(Role role) {
        // 检查角色编码是否已存在
        Role existRole = this.getRoleByCode(role.getRoleCode());
        if (existRole != null) {
            throw new BusinessException("角色编码已存在");
        }
        
        // 设置默认状态
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        
        this.save(role);
        return role;
    }

    /**
     * 更新角色
     * 
     * @param id 角色ID
     * @param role 角色信息
     * @return 更新后的角色
     */
    public Role updateRole(Long id, Role role) {
        Role existRole = this.getRoleById(id);
        
        // 更新字段
        if (StringUtils.hasText(role.getRoleName())) {
            existRole.setRoleName(role.getRoleName());
        }
        if (StringUtils.hasText(role.getDescription())) {
            existRole.setDescription(role.getDescription());
        }
        if (role.getStatus() != null) {
            existRole.setStatus(role.getStatus());
        }
        
        this.updateById(existRole);
        return existRole;
    }

    /**
     * 删除角色
     * 
     * @param id 角色ID
     */
    public void deleteRole(Long id) {
        Role role = this.getRoleById(id);
        this.removeById(role.getId());
    }

    /**
     * 批量删除角色
     * 
     * @param ids 角色ID列表
     */
    public void deleteRoles(List<Long> ids) {
        this.removeByIds(ids);
    }

    /**
     * 更新角色状态
     * 
     * @param id 角色ID
     * @param status 状态
     */
    public void updateStatus(Long id, Integer status) {
        Role role = this.getRoleById(id);
        role.setStatus(status);
        this.updateById(role);
    }

}