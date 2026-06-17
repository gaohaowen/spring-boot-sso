package com.example.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.common.result.Result;
import com.example.user.entity.Role;
import com.example.user.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 * 
 * 提供角色的列表、详情、创建、编辑、删除接口
 * 
 * @author example
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 分页查询角色列表
     * 
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @param roleName 角色名称（模糊查询）
     * @param roleCode 角色编码（模糊查询）
     * @param status 状态
     * @return 分页结果
     */
    @GetMapping
    public Result<IPage<Role>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        IPage<Role> page = roleService.pageRoles(pageNum, pageSize, roleName, roleCode, status);
        return Result.success(page);
    }

    /**
     * 获取所有启用的角色列表
     * 
     * @return 角色列表
     */
    @GetMapping("/enabled")
    public Result<List<Role>> listEnabled() {
        List<Role> roles = roleService.listEnabledRoles();
        return Result.success(roles);
    }

    /**
     * 获取角色详情
     * 
     * @param id 角色ID
     * @return 角色信息
     */
    @GetMapping("/{id}")
    public Result<Role> get(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        return Result.success(role);
    }

    /**
     * 创建角色
     * 
     * @param role 角色信息
     * @return 创建后的角色
     */
    @PostMapping
    public Result<Role> create(@RequestBody Role role) {
        Role createdRole = roleService.createRole(role);
        return Result.success(createdRole, "角色创建成功");
    }

    /**
     * 更新角色
     * 
     * @param id 角色ID
     * @param role 角色信息
     * @return 更新后的角色
     */
    @PutMapping("/{id}")
    public Result<Role> update(@PathVariable Long id, @RequestBody Role role) {
        Role updatedRole = roleService.updateRole(id, role);
        return Result.success(updatedRole, "角色更新成功");
    }

    /**
     * 删除角色
     * 
     * @param id 角色ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success(null, "角色删除成功");
    }

    /**
     * 批量删除角色
     * 
     * @param ids 角色ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        roleService.deleteRoles(ids);
        return Result.success(null, "批量删除成功");
    }

    /**
     * 更新角色状态
     * 
     * @param id 角色ID
     * @param status 状态（0-禁用，1-正常）
     * @return 操作结果
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        roleService.updateStatus(id, status);
        return Result.success(null, "状态更新成功");
    }

}