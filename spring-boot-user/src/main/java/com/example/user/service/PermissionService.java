package com.example.user.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.exception.BusinessException;
import com.example.user.entity.Permission;
import com.example.user.mapper.PermissionMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 权限服务类
 * 
 * 提供权限的 CRUD、分页、搜索等功能
 * 
 * @author example
 * @version 1.0.0
 */
@Service
public class PermissionService extends ServiceImpl<PermissionMapper, Permission> {

    /**
     * 分页查询权限列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param permissionName 权限名称（模糊查询）
     * @param permissionCode 权限编码（模糊查询）
     * @param permissionType 权限类型
     * @param status 状态
     * @return 分页结果
     */
    public IPage<Permission> pagePermissions(int pageNum, int pageSize, String permissionName, 
            String permissionCode, Integer permissionType, Integer status) {
        Page<Permission> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Permission> wrapper = new LambdaQueryWrapper<>();
        
        // 权限名称模糊查询
        if (StringUtils.hasText(permissionName)) {
            wrapper.like(Permission::getPermissionName, permissionName);
        }
        // 权限编码模糊查询
        if (StringUtils.hasText(permissionCode)) {
            wrapper.like(Permission::getPermissionCode, permissionCode);
        }
        // 权限类型查询
        if (permissionType != null) {
            wrapper.eq(Permission::getPermissionType, permissionType);
        }
        // 状态查询
        if (status != null) {
            wrapper.eq(Permission::getStatus, status);
        }
        // 按创建时间降序排序
        wrapper.orderByDesc(Permission::getCreateTime);
        
        return this.page(page, wrapper);
    }

    /**
     * 获取所有启用的权限
     * 
     * @return 权限列表
     */
    public List<Permission> listEnabledPermissions() {
        return this.lambdaQuery()
                .eq(Permission::getStatus, 1)
                .orderByAsc(Permission::getCreateTime)
                .list();
    }

    /**
     * 根据父级ID获取子权限列表
     * 
     * @param parentId 父级ID
     * @return 权限列表
     */
    public List<Permission> listByParentId(Long parentId) {
        return this.lambdaQuery()
                .eq(Permission::getParentId, parentId)
                .eq(Permission::getStatus, 1)
                .orderByAsc(Permission::getCreateTime)
                .list();
    }

    /**
     * 根据ID获取权限详情
     * 
     * @param id 权限ID
     * @return 权限信息
     */
    public Permission getPermissionById(Long id) {
        Permission permission = this.getById(id);
        if (permission == null) {
            throw new BusinessException("权限不存在");
        }
        return permission;
    }

    /**
     * 根据权限编码获取权限
     * 
     * @param permissionCode 权限编码
     * @return 权限信息
     */
    public Permission getPermissionByCode(String permissionCode) {
        return this.lambdaQuery()
                .eq(Permission::getPermissionCode, permissionCode)
                .one();
    }

    /**
     * 创建权限
     * 
     * @param permission 权限信息
     * @return 创建后的权限
     */
    public Permission createPermission(Permission permission) {
        // 检查权限编码是否已存在
        Permission existPermission = this.getPermissionByCode(permission.getPermissionCode());
        if (existPermission != null) {
            throw new BusinessException("权限编码已存在");
        }
        
        // 设置默认状态
        if (permission.getStatus() == null) {
            permission.setStatus(1);
        }
        // 设置默认父级ID
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        
        this.save(permission);
        return permission;
    }

    /**
     * 更新权限
     * 
     * @param id 权限ID
     * @param permission 权限信息
     * @return 更新后的权限
     */
    public Permission updatePermission(Long id, Permission permission) {
        Permission existPermission = this.getPermissionById(id);
        
        // 更新字段
        if (StringUtils.hasText(permission.getPermissionName())) {
            existPermission.setPermissionName(permission.getPermissionName());
        }
        if (StringUtils.hasText(permission.getPath())) {
            existPermission.setPath(permission.getPath());
        }
        if (StringUtils.hasText(permission.getDescription())) {
            existPermission.setDescription(permission.getDescription());
        }
        if (permission.getPermissionType() != null) {
            existPermission.setPermissionType(permission.getPermissionType());
        }
        if (permission.getParentId() != null) {
            existPermission.setParentId(permission.getParentId());
        }
        if (permission.getStatus() != null) {
            existPermission.setStatus(permission.getStatus());
        }
        
        this.updateById(existPermission);
        return existPermission;
    }

    /**
     * 删除权限
     * 
     * @param id 权限ID
     */
    public void deletePermission(Long id) {
        Permission permission = this.getPermissionById(id);
        // 检查是否有子权限
        long count = this.lambdaQuery()
                .eq(Permission::getParentId, id)
                .count();
        if (count > 0) {
            throw new BusinessException("存在子权限，无法删除");
        }
        this.removeById(permission.getId());
    }

    /**
     * 批量删除权限
     * 
     * @param ids 权限ID列表
     */
    public void deletePermissions(List<Long> ids) {
        this.removeByIds(ids);
    }

    /**
     * 更新权限状态
     * 
     * @param id 权限ID
     * @param status 状态
     */
    public void updateStatus(Long id, Integer status) {
        Permission permission = this.getPermissionById(id);
        permission.setStatus(status);
        this.updateById(permission);
    }

}