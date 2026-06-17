package com.example.book.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.book.entity.Borrow;
import com.example.book.service.BorrowService;
import com.example.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * 借阅管理控制器
 * 
 * 提供图书借阅、归还、借阅记录查询等功能
 * 
 * @author example
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/borrows")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    /**
     * 借阅图书
     * 
     * @param bookId 图书ID
     * @param quantity 借阅数量（默认1）
     * @param days 借阅天数（默认30）
     * @param jwt JWT Token
     * @return 借阅记录
     */
    @PostMapping("/borrow")
    public Result<Borrow> borrowBook(
            @RequestParam Long bookId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(defaultValue = "30") Integer days,
            @AuthenticationPrincipal Jwt jwt) {
        
        // 从 JWT Token 中获取用户信息
        Long userId = jwt.getClaim("user_id");
        String username = jwt.getClaim("username");
        
        if (userId == null || username == null) {
            return Result.fail("无法获取用户信息");
        }
        
        Borrow borrow = borrowService.borrowBook(bookId, userId, username, quantity, days);
        return Result.success(borrow, "借阅成功");
    }

    /**
     * 归还图书
     * 
     * @param borrowId 借阅ID
     * @param jwt JWT Token
     * @return 归还结果
     */
    @PostMapping("/return/{borrowId}")
    public Result<Borrow> returnBook(
            @PathVariable Long borrowId,
            @AuthenticationPrincipal Jwt jwt) {
        
        // 从 JWT Token 中获取用户信息
        Long userId = jwt.getClaim("user_id");
        
        if (userId == null) {
            return Result.fail("无法获取用户信息");
        }
        
        Borrow borrow = borrowService.returnBook(borrowId, userId);
        return Result.success(borrow, "归还成功");
    }

    /**
     * 查询我的借阅记录
     * 
     * @param page 页码（默认1）
     * @param size 每页大小（默认10）
     * @param status 借阅状态（可选）
     * @param jwt JWT Token
     * @return 借阅记录分页数据
     */
    @GetMapping("/my")
    public Result<Page<Borrow>> getMyBorrows(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal Jwt jwt) {
        
        // 从 JWT Token 中获取用户信息
        Long userId = jwt.getClaim("user_id");
        
        if (userId == null) {
            return Result.fail("无法获取用户信息");
        }
        
        Page<Borrow> borrowPage = borrowService.getUserBorrows(userId, page, size, status);
        return Result.success(borrowPage);
    }

    /**
     * 查询所有借阅记录（管理员）
     * 需要 ADMIN 权限
     * 
     * @param page 页码（默认1）
     * @param size 每页大小（默认10）
     * @param status 借阅状态（可选）
     * @param username 用户名（模糊查询）
     * @return 借阅记录分页数据
     */
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Page<Borrow>> getAllBorrows(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String username) {
        
        Page<Borrow> borrowPage = borrowService.getAllBorrows(page, size, status, username);
        return Result.success(borrowPage);
    }

    /**
     * 获取借阅详情
     * 
     * @param borrowId 借阅ID
     * @return 借阅记录
     */
    @GetMapping("/{borrowId}")
    public Result<Borrow> getBorrowDetail(@PathVariable Long borrowId) {
        Borrow borrow = borrowService.getBorrowDetail(borrowId);
        return Result.success(borrow);
    }

    /**
     * 检查逾期借阅记录（管理员）
     * 需要 ADMIN 权限
     * 
     * @return 更新的记录数
     */
    @PostMapping("/check-overdue")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Integer> checkOverdueBorrows() {
        int count = borrowService.checkOverdueBorrows();
        return Result.success(count, "逾期检查完成，更新记录数: " + count);
    }

    /**
     * 获取当前借阅数量
     * 
     * @param jwt JWT Token
     * @return 当前借阅数量
     */
    @GetMapping("/current-count")
    public Result<Long> getCurrentBorrowCount(@AuthenticationPrincipal Jwt jwt) {
        // 从 JWT Token 中获取用户信息
        Long userId = jwt.getClaim("user_id");
        
        if (userId == null) {
            return Result.fail("无法获取用户信息");
        }
        
        long count = borrowService.getCurrentBorrowCount(userId);
        return Result.success(count);
    }

}