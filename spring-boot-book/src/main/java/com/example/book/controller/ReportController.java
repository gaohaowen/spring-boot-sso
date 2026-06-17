package com.example.book.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.book.entity.Book;
import com.example.book.entity.Borrow;
import com.example.book.mapper.BookMapper;
import com.example.book.mapper.BorrowMapper;
import com.example.book.service.BorrowService;
import com.example.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 报表统计控制器
 * 
 * 提供借阅统计、图书排行等报表功能
 * 
 * @author example
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BorrowMapper borrowMapper;

    @Autowired
    private BorrowService borrowService;

    /**
     * 借阅统计
     * 需要 ADMIN 权限
     * 
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @return 借阅统计数据
     */
    @GetMapping("/borrow-statistics")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Map<String, Object>> getBorrowStatistics(
            @RequestParam(required = false) LocalDateTime startDate,
            @RequestParam(required = false) LocalDateTime endDate) {
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 统计总借阅次数
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            queryWrapper.ge(Borrow::getBorrowTime, startDate);
        }
        if (endDate != null) {
            queryWrapper.le(Borrow::getBorrowTime, endDate);
        }
        long totalBorrows = borrowMapper.selectCount(queryWrapper);
        statistics.put("totalBorrows", totalBorrows);
        
        // 统计当前借出数量
        LambdaQueryWrapper<Borrow> currentQueryWrapper = new LambdaQueryWrapper<>();
        currentQueryWrapper.eq(Borrow::getStatus, 0); // 已借出
        long currentBorrows = borrowMapper.selectCount(currentQueryWrapper);
        statistics.put("currentBorrows", currentBorrows);
        
        // 统计已归还数量
        LambdaQueryWrapper<Borrow> returnedQueryWrapper = new LambdaQueryWrapper<>();
        returnedQueryWrapper.eq(Borrow::getStatus, 1); // 已归还
        long returnedBorrows = borrowMapper.selectCount(returnedQueryWrapper);
        statistics.put("returnedBorrows", returnedBorrows);
        
        // 统计逾期数量
        LambdaQueryWrapper<Borrow> overdueQueryWrapper = new LambdaQueryWrapper<>();
        overdueQueryWrapper.eq(Borrow::getStatus, 2); // 已逾期
        long overdueBorrows = borrowMapper.selectCount(overdueQueryWrapper);
        statistics.put("overdueBorrows", overdueBorrows);
        
        // 计算归还率
        if (totalBorrows > 0) {
            double returnRate = (double) returnedBorrows / totalBorrows * 100;
            statistics.put("returnRate", String.format("%.2f%%", returnRate));
        } else {
            statistics.put("returnRate", "0%");
        }
        
        return Result.success(statistics);
    }

    /**
     * 图书借阅排行
     * 
     * @param limit 数量限制（默认10）
     * @param orderBy 排序方式：borrow-按借阅次数，stock-按库存
     * @return 图书排行列表
     */
    @GetMapping("/book-ranking")
    public Result<List<Map<String, Object>>> getBookRanking(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(defaultValue = "borrow") String orderBy) {
        
        List<Map<String, Object>> rankingList = new ArrayList<>();
        
        // 获取所有上架图书
        LambdaQueryWrapper<Book> bookQueryWrapper = new LambdaQueryWrapper<>();
        bookQueryWrapper.eq(Book::getStatus, 1);
        List<Book> books = bookMapper.selectList(bookQueryWrapper);
        
        // 统计每本书的借阅次数
        for (Book book : books) {
            long borrowCount = borrowService.getBorrowCountByBookId(book.getId());
            
            Map<String, Object> bookInfo = new HashMap<>();
            bookInfo.put("id", book.getId());
            bookInfo.put("name", book.getName());
            bookInfo.put("author", book.getAuthor());
            bookInfo.put("borrowCount", borrowCount);
            bookInfo.put("stock", book.getStock());
            bookInfo.put("availableStock", book.getAvailableStock());
            
            rankingList.add(bookInfo);
        }
        
        // 排序
        if ("borrow".equals(orderBy)) {
            rankingList.sort((a, b) -> Long.compare(
                    (Long) b.get("borrowCount"), 
                    (Long) a.get("borrowCount")
            ));
        } else if ("stock".equals(orderBy)) {
            rankingList.sort((a, b) -> Integer.compare(
                    (Integer) b.get("stock"), 
                    (Integer) a.get("stock")
            ));
        }
        
        // 限制数量
        if (rankingList.size() > limit) {
            rankingList = rankingList.subList(0, limit);
        }
        
        return Result.success(rankingList);
    }

    /**
     * 用户借阅排行
     * 需要 ADMIN 权限
     * 
     * @param limit 数量限制（默认10）
     * @return 用户借阅排行列表
     */
    @GetMapping("/user-ranking")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<List<Map<String, Object>>> getUserRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        
        List<Map<String, Object>> rankingList = new ArrayList<>();
        
        // 获取所有借阅记录
        List<Borrow> borrows = borrowMapper.selectList(null);
        
        // 按用户分组统计
        Map<Long, Long> userBorrowCountMap = borrows.stream()
                .collect(Collectors.groupingBy(
                        Borrow::getUserId,
                        Collectors.counting()
                ));
        
        Map<Long, String> usernameMap = borrows.stream()
                .collect(Collectors.toMap(
                        Borrow::getUserId,
                        Borrow::getUsername,
                        (existing, replacement) -> existing
                ));
        
        // 构建排行列表
        for (Map.Entry<Long, Long> entry : userBorrowCountMap.entrySet()) {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("userId", entry.getKey());
            userInfo.put("username", usernameMap.get(entry.getKey()));
            userInfo.put("borrowCount", entry.getValue());
            
            rankingList.add(userInfo);
        }
        
        // 按借阅次数排序
        rankingList.sort((a, b) -> Long.compare(
                (Long) b.get("borrowCount"), 
                (Long) a.get("borrowCount")
        ));
        
        // 限制数量
        if (rankingList.size() > limit) {
            rankingList = rankingList.subList(0, limit);
        }
        
        return Result.success(rankingList);
    }

    /**
     * 库存统计
     * 
     * @return 库存统计数据
     */
    @GetMapping("/stock-statistics")
    public Result<Map<String, Object>> getStockStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 统计图书总数
        LambdaQueryWrapper<Book> bookQueryWrapper = new LambdaQueryWrapper<>();
        bookQueryWrapper.eq(Book::getStatus, 1);
        long totalBooks = bookMapper.selectCount(bookQueryWrapper);
        statistics.put("totalBooks", totalBooks);
        
        // 统计总库存
        List<Book> books = bookMapper.selectList(bookQueryWrapper);
        int totalStock = books.stream()
                .mapToInt(Book::getStock)
                .sum();
        statistics.put("totalStock", totalStock);
        
        // 统计可借库存
        int totalAvailableStock = books.stream()
                .mapToInt(Book::getAvailableStock)
                .sum();
        statistics.put("totalAvailableStock", totalAvailableStock);
        
        // 统计已借出数量
        int borrowedStock = totalStock - totalAvailableStock;
        statistics.put("borrowedStock", borrowedStock);
        
        // 计算利用率
        if (totalStock > 0) {
            double utilizationRate = (double) borrowedStock / totalStock * 100;
            statistics.put("utilizationRate", String.format("%.2f%%", utilizationRate));
        } else {
            statistics.put("utilizationRate", "0%");
        }
        
        return Result.success(statistics);
    }

    /**
     * 分类统计
     * 
     * @return 分类统计数据
     */
    @GetMapping("/category-statistics")
    public Result<List<Map<String, Object>>> getCategoryStatistics() {
        List<Map<String, Object>> statisticsList = new ArrayList<>();
        
        // 获取所有上架图书
        LambdaQueryWrapper<Book> bookQueryWrapper = new LambdaQueryWrapper<>();
        bookQueryWrapper.eq(Book::getStatus, 1);
        List<Book> books = bookMapper.selectList(bookQueryWrapper);
        
        // 按分类分组统计
        Map<Long, List<Book>> categoryBookMap = books.stream()
                .collect(Collectors.groupingBy(Book::getCategoryId));
        
        // 构建统计数据
        for (Map.Entry<Long, List<Book>> entry : categoryBookMap.entrySet()) {
            Map<String, Object> categoryInfo = new HashMap<>();
            categoryInfo.put("categoryId", entry.getKey());
            categoryInfo.put("bookCount", entry.getValue().size());
            
            int totalStock = entry.getValue().stream()
                    .mapToInt(Book::getStock)
                    .sum();
            categoryInfo.put("totalStock", totalStock);
            
            int availableStock = entry.getValue().stream()
                    .mapToInt(Book::getAvailableStock)
                    .sum();
            categoryInfo.put("availableStock", availableStock);
            
            statisticsList.add(categoryInfo);
        }
        
        // 按图书数量排序
        statisticsList.sort((a, b) -> Integer.compare(
                (Integer) b.get("bookCount"), 
                (Integer) a.get("bookCount")
        ));
        
        return Result.success(statisticsList);
    }

    /**
     * 逾期统计
     * 需要 ADMIN 权限
     * 
     * @return 逾期统计数据
     */
    @GetMapping("/overdue-statistics")
    @PreAuthorize("hasAuthority('SCOPE_admin')")
    public Result<Map<String, Object>> getOverdueStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取所有逾期借阅记录
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Borrow::getStatus, 2); // 已逾期
        List<Borrow> overdueBorrows = borrowMapper.selectList(queryWrapper);
        
        // 统计逾期总数
        statistics.put("totalOverdue", overdueBorrows.size());
        
        // 统计逾期用户数
        long overdueUserCount = overdueBorrows.stream()
                .map(Borrow::getUserId)
                .distinct()
                .count();
        statistics.put("overdueUserCount", overdueUserCount);
        
        // 统计逾期图书数
        long overdueBookCount = overdueBorrows.stream()
                .map(Borrow::getBookId)
                .distinct()
                .count();
        statistics.put("overdueBookCount", overdueBookCount);
        
        // 计算平均逾期天数
        if (!overdueBorrows.isEmpty()) {
            double avgOverdueDays = overdueBorrows.stream()
                    .mapToInt(Borrow::getOverdueDays)
                    .average()
                    .orElse(0);
            statistics.put("avgOverdueDays", String.format("%.1f", avgOverdueDays));
            
            // 统计最长逾期天数
            int maxOverdueDays = overdueBorrows.stream()
                    .mapToInt(Borrow::getOverdueDays)
                    .max()
                    .orElse(0);
            statistics.put("maxOverdueDays", maxOverdueDays);
        } else {
            statistics.put("avgOverdueDays", "0");
            statistics.put("maxOverdueDays", 0);
        }
        
        return Result.success(statistics);
    }

}