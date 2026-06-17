package com.example.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper 接口
 * 
 * 提供用户数据访问操作
 * 
 * @author example
 * @version 1.0.0
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}