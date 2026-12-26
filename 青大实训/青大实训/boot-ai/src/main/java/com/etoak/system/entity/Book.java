package com.etoak.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图书实体类，对应数据库 book 表
 */
@Data
@TableName("book")
public class Book {

    /**
     * 主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 图书编号（唯一）
     */
    private String bookNo;

    /**
     * 书名
     */
    private String title;

    /**
     * 作者
     */
    private String author;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * ISBN
     */
    private String isbn;

    /**
     * 分类ID（category.id）
     */
    private Long categoryId;

    /**
     * 总库存
     */
    private Integer totalStock;

    /**
     * 可借库存
     */
    private Integer availableStock;

    /**
     * 封面地址
     */
    private String cover;

    /**
     * 简介
     */
    private String description;

    /**
     * 逻辑删除标记：0-未删除 1-已删除（响应时不返回）
     */
    @JsonIgnore
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 分类名称（非数据库字段，查询时填充）
     */
    @TableField(exist = false)
    private String categoryName;
}
