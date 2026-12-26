package com.etoak.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 借阅记录实体类，对应数据库 borrow_record 表
 */
@Data
@TableName("borrow_record")
public class BorrowRecord {

    /**
     * 主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图书ID（book.id）
     */
    private Long bookId;

    /**
     * 图书编号（冗余，便于展示）
     */
    private String bookNo;

    /**
     * 书名（冗余，便于展示）
     */
    private String bookTitle;

    /**
     * 借阅人ID（user.id）
     */
    private Long userId;

    /**
     * 借阅人账号（冗余，便于展示）
     */
    private String username;

    /**
     * 借出时间
     */
    private LocalDateTime borrowTime;

    /**
     * 应还时间
     */
    private LocalDateTime dueTime;

    /**
     * 归还时间
     */
    private LocalDateTime returnTime;

    /**
     * 状态：1-借阅中 2-已归还
     */
    private Integer status;

    /**
     * 是否逾期：0-否 1-是
     */
    private Integer overdue;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 逾期天数（非数据库字段，查询时计算）
     */
    @TableField(exist = false)
    private Integer overdueDays;
}
