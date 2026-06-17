package com.example.book.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.book.entity.Book;
import com.example.book.service.BookService;
import com.example.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 图书管理控制器
 * 
 * 提供图书的增删改查、库存管理等功能
 * 
 * @author example
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    /**
     * 分页查询图书列表
     * 
     * @param page 页码（默认1）
     * @param size 每页大小（默认10）
     * @param name 图书名称（模糊查询）
     * @param author 作者（模糊查询）
     * @param categoryId 分类ID
     * @return 图书分页数据
     */
    @GetMapping
    public Result<Page<Book>> getBookList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Long categoryId) {
        Page<Book> bookPage = bookService.getBookPage(page, size, name, author, categoryId);
        return Result.success(bookPage);
    }

    /**
     * 获取图书详情
     * 
     * @param id 图书ID
     * @return 图书信息
     */
    @GetMapping("/{id}")
    public Result<Book> getBookDetail(@PathVariable Long id) {
        Book book = bookService.getBookDetail(id);
        return Result.success(book);
    }

    /**
     * 创建图书
     * 需要 ADMIN 权限
     * 
     * @param book 图书信息
     * @return 创建后的图书
     */
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Book> createBook(@RequestBody Book book) {
        Book createdBook = bookService.createBook(book);
        return Result.success(createdBook, "图书创建成功");
    }

    /**
     * 更新图书信息
     * 需要 ADMIN 权限
     * 
     * @param id 图书ID
     * @param book 图书信息
     * @return 更新后的图书
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        Book updatedBook = bookService.updateBook(id, book);
        return Result.success(updatedBook, "图书更新成功");
    }

    /**
     * 删除图书
     * 需要 ADMIN 权限
     * 
     * @param id 图书ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return Result.success(null, "图书删除成功");
    }

    /**
     * 上架图书
     * 需要 ADMIN 权限
     * 
     * @param id 图书ID
     * @return 操作结果
     */
    @PostMapping("/{id}/上架")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Void>上架Book(@PathVariable Long id) {
        bookService.updateStatus(id, 1);
        return Result.success(null, "图书上架成功");
    }

    /**
     * 下架图书
     * 需要 ADMIN 权限
     * 
     * @param id 图书ID
     * @return 操作结果
     */
    @PostMapping("/{id}/下架")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Void>下架Book(@PathVariable Long id) {
        bookService.updateStatus(id, 0);
        return Result.success(null, "图书下架成功");
    }

    /**
     * 更新图书库存
     * 需要 ADMIN 权限
     * 
     * @param id 图书ID
     * @param stock 库存数量
     * @return 操作结果
     */
    @PostMapping("/{id}/stock")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Void> updateStock(@PathVariable Long id, @RequestParam Integer stock) {
        Book book = bookService.getById(id);
        if (book == null) {
            return Result.fail("图书不存在");
        }
        
        // 计算库存变化
        int stockChange = stock - book.getStock();
        book.setStock(stock);
        book.setAvailableStock(book.getAvailableStock() + stockChange);
        
        bookService.updateById(book);
        return Result.success(null, "库存更新成功");
    }

    /**
     * 获取热门图书列表
     * 
     * @param limit 数量限制（默认10）
     * @return 热门图书列表
     */
    @GetMapping("/hot")
    public Result<List<Book>> getHotBooks(@RequestParam(defaultValue = "10") Integer limit) {
        List<Book> hotBooks = bookService.getHotBooks(limit);
        return Result.success(hotBooks);
    }

}