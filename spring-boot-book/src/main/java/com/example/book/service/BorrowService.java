package com.example.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.book.entity.Book;
import com.example.book.entity.Borrow;
import com.example.book.mapper.BookMapper;
import com.example.book.mapper.BorrowMapper;
import com.example.common.exception.BusinessException;
import com.example.common.redis.RedisLockUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 借阅服务类
 * 
 * 提供图书借阅、归还、借阅记录查询等功能
 * 使用 Redis 分布式锁防止超借
 * 
 * @author example
 * @version 1.0.0
 */
@Service
public class BorrowService extends ServiceImpl<BorrowMapper, Borrow> {

    private static final Logger log = LoggerFactory.getLogger(BorrowService.class);

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private RedisLockUtil redisLockUtil;

    /**
     * 借阅图书
     * 使用 Redis 分布式锁防止超借
     * 
     * @param bookId 图书ID
     * @param userId 用户ID
     * @param username 用户名
     * @param quantity 借阅数量
     * @param days 借阅天数
     * @return 借阅记录
     */
    @Transactional(rollbackFor = Exception.class)
    public Borrow borrowBook(Long bookId, Long userId, String username, Integer quantity, Integer days) {
        // 使用分布式锁防止超借
        String lockKey = "borrow:book:" + bookId;
        String lockValue = redisLockUtil.tryLock(lockKey, 30);
        
        if (lockValue == null) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }
        
        try {
            // 检查图书是否存在
            Book book = bookMapper.selectById(bookId);
            if (book == null) {
                throw new BusinessException("图书不存在");
            }
            
            // 检查图书状态
            if (book.getStatus() != 1) {
                throw new BusinessException("图书已下架，无法借阅");
            }
            
            // 检查库存是否充足
            if (book.getAvailableStock() < quantity) {
                throw new BusinessException("库存不足，当前可借数量: " + book.getAvailableStock());
            }
            
            // 检查用户是否已借阅该图书且未归还
            LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Borrow::getBookId, bookId);
            queryWrapper.eq(Borrow::getUserId, userId);
            queryWrapper.eq(Borrow::getStatus, 0); // 已借出状态
            if (this.count(queryWrapper) > 0) {
                throw new BusinessException("您已借阅该图书，请先归还后再借");
            }
            
            // 创建借阅记录
            Borrow borrow = Borrow.builder()
                    .bookId(bookId)
                    .userId(userId)
                    .username(username)
                    .quantity(quantity)
                    .borrowTime(LocalDateTime.now())
                    .dueTime(LocalDateTime.now().plusDays(days))
                    .status(0) // 已借出
                    .overdueDays(0)
                    .build();
            
            this.save(borrow);
            
            // 减少可借库存
            int rows = bookMapper.decreaseAvailableStock(bookId, quantity);
            if (rows <= 0) {
                throw new BusinessException("借阅失败，库存不足");
            }
            
            log.info("借阅图书成功，借阅ID: {}, 用户: {}, 图书: {}, 数量: {}", 
                    borrow.getId(), username, book.getName(), quantity);
            
            return borrow;
        } finally {
            // 释放分布式锁
            redisLockUtil.releaseLock(lockKey, lockValue);
        }
    }

    /**
     * 归还图书
     * 
     * @param borrowId 借阅ID
     * @param userId 用户ID
     * @return 归还结果
     */
    @Transactional(rollbackFor = Exception.class)
    public Borrow returnBook(Long borrowId, Long userId) {
        Borrow borrow = this.getById(borrowId);
        if (borrow == null) {
            throw new BusinessException("借阅记录不存在");
        }
        
        // 检查是否是本人的借阅记录
        if (!borrow.getUserId().equals(userId)) {
            throw new BusinessException("无权归还他人的借阅记录");
        }
        
        // 检查是否已归还
        if (borrow.getStatus() == 1) {
            throw new BusinessException("该图书已归还");
        }
        
        // 更新借阅记录
        borrow.setReturnTime(LocalDateTime.now());
        borrow.setStatus(1); // 已归还
        
        // 检查是否逾期
        if (borrow.getDueTime() != null && LocalDateTime.now().isAfter(borrow.getDueTime())) {
            borrow.setStatus(2); // 已逾期
            long overdueDays = ChronoUnit.DAYS.between(borrow.getDueTime(), LocalDateTime.now());
            borrow.setOverdueDays((int) overdueDays);
        }
        
        this.updateById(borrow);
        
        // 增加可借库存
        bookMapper.increaseAvailableStock(borrow.getBookId(), borrow.getQuantity());
        
        log.info("归还图书成功，借阅ID: {}, 用户ID: {}", borrowId, userId);
        return borrow;
    }

    /**
     * 查询用户的借阅记录
     * 
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param status 借阅状态（可选）
     * @return 借阅记录分页数据
     */
    public Page<Borrow> getUserBorrows(Long userId, Integer page, Integer size, Integer status) {
        Page<Borrow> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        
        queryWrapper.eq(Borrow::getUserId, userId);
        
        if (status != null) {
            queryWrapper.eq(Borrow::getStatus, status);
        }
        
        queryWrapper.orderByDesc(Borrow::getCreateTime);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 查询所有借阅记录（管理员）
     * 
     * @param page 页码
     * @param size 每页大小
     * @param status 借阅状态（可选）
     * @param username 用户名（模糊查询）
     * @return 借阅记录分页数据
     */
    public Page<Borrow> getAllBorrows(Integer page, Integer size, Integer status, String username) {
        Page<Borrow> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        
        if (status != null) {
            queryWrapper.eq(Borrow::getStatus, status);
        }
        
        if (username != null && !username.trim().isEmpty()) {
            queryWrapper.like(Borrow::getUsername, username);
        }
        
        queryWrapper.orderByDesc(Borrow::getCreateTime);
        
        return this.page(pageParam, queryWrapper);
    }

    /**
     * 获取借阅详情
     * 
     * @param borrowId 借阅ID
     * @return 借阅记录
     */
    public Borrow getBorrowDetail(Long borrowId) {
        Borrow borrow = this.getById(borrowId);
        if (borrow == null) {
            throw new BusinessException("借阅记录不存在");
        }
        return borrow;
    }

    /**
     * 检查逾期借阅记录
     * 定时任务可以调用此方法更新逾期状态
     * 
     * @return 更新的记录数
     */
    @Transactional(rollbackFor = Exception.class)
    public int checkOverdueBorrows() {
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Borrow::getStatus, 0); // 已借出
        queryWrapper.lt(Borrow::getDueTime, LocalDateTime.now()); // 已逾期
        
        List<Borrow> overdueBorrows = this.list(queryWrapper);
        
        for (Borrow borrow : overdueBorrows) {
            borrow.setStatus(2); // 已逾期
            long overdueDays = ChronoUnit.DAYS.between(borrow.getDueTime(), LocalDateTime.now());
            borrow.setOverdueDays((int) overdueDays);
            this.updateById(borrow);
        }
        
        log.info("检查逾期借阅记录完成，更新记录数: {}", overdueBorrows.size());
        return overdueBorrows.size();
    }

    /**
     * 获取图书的借阅次数
     * 
     * @param bookId 图书ID
     * @return 借阅次数
     */
    public long getBorrowCountByBookId(Long bookId) {
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Borrow::getBookId, bookId);
        return this.count(queryWrapper);
    }

    /**
     * 获取用户的当前借阅数量
     * 
     * @param userId 用户ID
     * @return 当前借阅数量
     */
    public long getCurrentBorrowCount(Long userId) {
        LambdaQueryWrapper<Borrow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Borrow::getUserId, userId);
        queryWrapper.eq(Borrow::getStatus, 0); // 已借出
        return this.count(queryWrapper);
    }

}