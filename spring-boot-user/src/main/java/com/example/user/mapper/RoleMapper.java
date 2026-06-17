package com.example.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.user.entity.Role;
import org.apache.ibatis.annotations.Mapper;

/**
 * 角色 Mapper 接口
 * 
 * 提供角色数据访问操作
 * 
 * @author example
 * @version 1.0.0
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

}