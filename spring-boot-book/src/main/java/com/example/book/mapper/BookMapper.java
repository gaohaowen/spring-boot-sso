package com.example.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.book.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 图书 Mapper 接口
 * 
 * @author example
 * @version 1.0.0
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 减少可借库存
     * 
     * @param bookId 图书ID
     * @param quantity 数量
     * @return 影响行数
     */
    int decreaseAvailableStock(@Param("bookId") Long bookId, @Param("quantity") Integer quantity);

    /**
     * 增加可借库存
     * 
     * @param bookId 图书ID
     * @param quantity 数量
     * @return 影响行数
     */
    int increaseAvailableStock(@Param("bookId") Long bookId, @Param("quantity") Integer quantity);

}