package com.example.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.book.entity.Borrow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 借阅记录 Mapper 接口
 * 
 * @author example
 * @version 1.0.0
 */
@Mapper
public interface BorrowMapper extends BaseMapper<Borrow> {

}