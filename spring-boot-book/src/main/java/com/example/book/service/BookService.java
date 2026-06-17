package com.example.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.book.entity.Book;
import com.example.book.mapper.BookMapper;
import com.example.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 图书服务类
 * 
 * 提供图书的增删改查、库存管理等功能
 * 
 * @author example
 * @version 1.0.0
 */
@Service
public class BookService extends ServiceImpl<BookMapper, Book> {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    /**
     * 分页查询图书列表
     * 
     * @param page 页码
     * @param size 每页大小
     * @param name 图书名称（模糊查询）
     * @param author 作者（模糊查询）
     * @param categoryId 分类ID
     * @return 图书分页数据
     */
    public Page<Book> getBookPage(Integer page, Integer size, String name, String author, Long categoryId) {
        Page<Book> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        
        // 模糊查询图书名称
        if (name != null && !name.trim().isEmpty()) {
            queryWrapper.like(Book::getName, name);
        }
        
        // 模糊查询作者
        if (author != null && !author.trim().isEmpty()) {
            queryWrapper.like(Book::getAuthor, author);
        }
        
        // 按分类查询
        if (categoryId != null) {
            queryWrapper.eq(Book::getCategoryId, categoryId);
        }
        
        // 只查询上架的图书
        queryWrapper.eq(Book::getStatus, 1);
        
        // 按创建时间倒序排列
        queryWrapper.orderByDesc(Book::getCreateTime);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 获取图书详情
     * 
     * @param id 图书ID
     * @return 图书信息
     */
    public Book getBookDetail(Long id) {
        Book book = this.getById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        return book;
    }

    /**
     * 创建图书
     * 
     * @param book 图书信息
     * @return 创建后的图书
     */
    @Transactional(rollbackFor = Exception.class)
    public Book createBook(Book book) {
        // 检查ISBN是否已存在
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Book::getIsbn, book.getIsbn());
        if (this.count(queryWrapper) > 0) {
            throw new BusinessException("ISBN已存在");
        }
        
        // 设置初始可借库存等于总库存
        if (book.getAvailableStock() == null) {
            book.setAvailableStock(book.getStock());
        }
        
        // 设置默认状态为上架
        if (book.getStatus() == null) {
            book.setStatus(1);
        }
        
        this.save(book);
        log.info("创建图书成功，图书ID: {}, 图书名称: {}", book.getId(), book.getName());
        return book;
    }

    /**
     * 更新图书信息
     * 
     * @param id 图书ID
     * @param book 图书信息
     * @return 更新后的图书
     */
    @Transactional(rollbackFor = Exception.class)
    public Book updateBook(Long id, Book book) {
        Book existingBook = this.getById(id);
        if (existingBook == null) {
            throw new BusinessException("图书不存在");
        }
        
        // 如果修改了ISBN，检查是否与其他图书重复
        if (book.getIsbn() != null && !book.getIsbn().equals(existingBook.getIsbn())) {
            LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Book::getIsbn, book.getIsbn());
            queryWrapper.ne(Book::getId, id);
            if (this.count(queryWrapper) > 0) {
                throw new BusinessException("ISBN已被其他图书使用");
            }
        }
        
        // 更新图书信息
        book.setId(id);
        this.updateById(book);
        log.info("更新图书成功，图书ID: {}", id);
        return this.getById(id);
    }

    /**
     * 删除图书
     * 
     * @param id 图书ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteBook(Long id) {
        Book book = this.getById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        // 检查是否有未归还的借阅记录
        if (book.getAvailableStock() < book.getStock()) {
            throw new BusinessException("该图书有未归还的借阅记录，无法删除");
        }
        
        this.removeById(id);
        log.info("删除图书成功，图书ID: {}", id);
    }

    /**
     * 检查库存是否充足
     * 
     * @param bookId 图书ID
     * @param quantity 数量
     * @return 是否充足
     */
    public boolean checkStock(Long bookId, Integer quantity) {
        Book book = this.getById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        if (book.getStatus() != 1) {
            throw new BusinessException("图书已下架");
        }
        
        return book.getAvailableStock() >= quantity;
    }

    /**
     * 减少可借库存
     * 
     * @param bookId 图书ID
     * @param quantity 数量
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseStock(Long bookId, Integer quantity) {
        Book book = this.getById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        if (book.getAvailableStock() < quantity) {
            throw new BusinessException("库存不足");
        }
        
        int rows = baseMapper.decreaseAvailableStock(bookId, quantity);
        if (rows > 0) {
            log.info("减少库存成功，图书ID: {}, 数量: {}", bookId, quantity);
            return true;
        }
        return false;
    }

    /**
     * 增加可借库存
     * 
     * @param bookId 图书ID
     * @param quantity 数量
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseStock(Long bookId, Integer quantity) {
        Book book = this.getById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        int rows = baseMapper.increaseAvailableStock(bookId, quantity);
        if (rows > 0) {
            log.info("增加库存成功，图书ID: {}, 数量: {}", bookId, quantity);
            return true;
        }
        return false;
    }

    /**
     * 更新图书状态（上架/下架）
     * 
     * @param id 图书ID
     * @param status 状态：0-下架，1-上架
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        Book book = this.getById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        book.setStatus(status);
        this.updateById(book);
        log.info("更新图书状态成功，图书ID: {}, 状态: {}", id, status);
    }

    /**
     * 获取热门图书列表
     * 
     * @param limit 数量限制
     * @return 热门图书列表
     */
    public List<Book> getHotBooks(Integer limit) {
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Book::getStatus, 1);
        queryWrapper.orderByDesc(Book::getStock);
        queryWrapper.last("LIMIT " + limit);
        return this.list(queryWrapper);
    }

}