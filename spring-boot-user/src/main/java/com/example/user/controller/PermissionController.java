package com.example.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.result.Result;
import com.example.user.entity.Permission;
import com.example.user.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限管理控制器
 * 
 * 提供权限的列表、详情、创建、编辑、删除接口
 * 
 * @author example
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 分页查询权限列表
     * 
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @param permissionName 权限名称（模糊查询）
     * @param permissionCode 权限编码（模糊查询）
     * @param permissionType 权限类型
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping
    public Result<IPage<Permission>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String permissionName,
            @RequestParam(required = false) String permissionCode,
            @RequestParam(required = false) Integer permissionType,
            @RequestParam(required = false) Integer status) {
        IPage<Permission> page = permissionService.pagePermissions(pageNum, pageSize, 
                permissionName, permissionCode, permissionType, status);
        return Result.success(page);
    }

    /**
     * 获取所有启用的权限列表
     * 
     * @return 权限列表
     */
    @GetMapping("/enabled")
    public Result<List<Permission>> listEnabled() {
        List<Permission> permissions = permissionService.listEnabledPermissions();
        return Result.success(permissions);
    }

    /**
     * 根据父级ID获取子权限列表
     * 
     * @param parentId 父级ID
     * @return 权限列表
     */
    @GetMapping("/children/{parentId}")
    public Result<List<Permission>> listByParentId(@PathVariable Long parentId) {
        List<Permission> permissions = permissionService.listByParentId(parentId);
        return Result.success(permissions);
    }

    /**
     * 获取权限详情
     * 
     * @param id 权限ID
     * @return 权限信息
     */
    @GetMapping("/{id}")
    public Result<Permission> get(@PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        return Result.success(permission);
    }

    /**
     * 创建权限
     * 
     * @param permission 权限信息
     * @return 创建后的权限
     */
    @PostMapping
    public Result<Permission> create(@RequestBody Permission permission) {
        Permission createdPermission = permissionService.createPermission(permission);
        return Result.success(createdPermission, "权限创建成功");
    }

    /**
     * 更新权限
     * 
     * @param id 权限ID
     * @param permission 权限信息
     * @return 更新后的权限
     */
    @PutMapping("/{id}")
    public Result<Permission> update(@PathVariable Long id, @RequestBody Permission permission) {
        Permission updatedPermission = permissionService.updatePermission(id, permission);
        return Result.success(updatedPermission, "权限更新成功");
    }

    /**
     * 删除权限
     * 
     * @param id 权限ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success(null, "权限删除成功");
    }

    /**
     * 批量删除权限
     * 
     * @param ids 权限ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        permissionService.deletePermissions(ids);
        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新权限状态
     * 
     * @param id 权限ID
     * @param status 状态（0-禁用，1-正常）
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        permissionService.updateStatus(id, status);
        return Result.success(null, "状态更新成功");
    }

}