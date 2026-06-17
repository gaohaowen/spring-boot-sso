package com.example.book.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 借阅记录实体类
 * 
 * @author example
 * @version 1.0.0
 */
@TableName("borrow")
public class Borrow implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 借阅ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 图书ID
     */
    @TableField("book_id")
    private Long bookId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 借阅数量
     */
    @TableField("quantity")
    private Integer quantity;

    /**
     * 借阅时间
     */
    @TableField(value = "borrow_time", fill = FieldFill.INSERT)
    private LocalDateTime borrowTime;

    /**
     * 应还时间
     */
    @TableField("due_time")
    private LocalDateTime dueTime;

    /**
     * 实际归还时间
     */
    @TableField("return_time")
    private LocalDateTime returnTime;

    /**
     * 借阅状态：0-已借出，1-已归还，2-已逾期
     */
    @TableField("status")
    private Integer status;

    /**
     * 逾期天数
     */
    @TableField("overdue_days")
    private Integer overdueDays;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除标记：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    // Getter and Setter methods

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getBorrowTime() {
        return borrowTime;
    }

    public void setBorrowTime(LocalDateTime borrowTime) {
        this.borrowTime = borrowTime;
    }

    public LocalDateTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalDateTime dueTime) {
        this.dueTime = dueTime;
    }

    public LocalDateTime getReturnTime() {
        return returnTime;
    }

    public void setReturnTime(LocalDateTime returnTime) {
        this.returnTime = returnTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(Integer overdueDays) {
        this.overdueDays = overdueDays;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    // 无参构造函数
    public Borrow() {
    }

    // 全参构造函数
    public Borrow(Long id, Long bookId, Long userId, String username, Integer quantity,
                   LocalDateTime borrowTime, LocalDateTime dueTime, LocalDateTime returnTime,
                   Integer status, Integer overdueDays, String remark,
                   LocalDateTime createTime, LocalDateTime updateTime, Integer deleted) {
        this.id = id;
        this.bookId = bookId;
        this.userId = userId;
        this.username = username;
        this.quantity = quantity;
        this.borrowTime = borrowTime;
        this.dueTime = dueTime;
        this.returnTime = returnTime;
        this.status = status;
        this.overdueDays = overdueDays;
        this.remark = remark;
        this.createTime = createTime;
        this.updateTime = updateTime;
        this.deleted = deleted;
    }

    // Builder 模式
    public static BorrowBuilder builder() {
        return new BorrowBuilder();
    }

    public static class BorrowBuilder {
        private Long id;
        private Long bookId;
        private Long userId;
        private String username;
        private Integer quantity;
        private LocalDateTime borrowTime;
        private LocalDateTime dueTime;
        private LocalDateTime returnTime;
        private Integer status;
        private Integer overdueDays;
        private String remark;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
        private Integer deleted;

        public BorrowBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public BorrowBuilder bookId(Long bookId) {
            this.bookId = bookId;
            return this;
        }

        public BorrowBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public BorrowBuilder username(String username) {
            this.username = username;
            return this;
        }

        public BorrowBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public BorrowBuilder borrowTime(LocalDateTime borrowTime) {
            this.borrowTime = borrowTime;
            return this;
        }

        public BorrowBuilder dueTime(LocalDateTime dueTime) {
            this.dueTime = dueTime;
            return this;
        }

        public BorrowBuilder returnTime(LocalDateTime returnTime) {
            this.returnTime = returnTime;
            return this;
        }

        public BorrowBuilder status(Integer status) {
            this.status = status;
            return this;
        }

        public BorrowBuilder overdueDays(Integer overdueDays) {
            this.overdueDays = overdueDays;
            return this;
        }

        public BorrowBuilder remark(String remark) {
            this.remark = remark;
            return this;
        }

        public BorrowBuilder createTime(LocalDateTime createTime) {
            this.createTime = createTime;
            return this;
        }

        public BorrowBuilder updateTime(LocalDateTime updateTime) {
            this.updateTime = updateTime;
            return this;
        }

        public BorrowBuilder deleted(Integer deleted) {
            this.deleted = deleted;
            return this;
        }

        public Borrow build() {
            return new Borrow(id, bookId, userId, username, quantity, borrowTime,
                    dueTime, returnTime, status, overdueDays, remark,
                    createTime, updateTime, deleted);
        }
    }

}