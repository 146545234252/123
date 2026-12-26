package com.etoak.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 图书统计返回结构
 */
@Data
public class BookStatisticsVO {

    /**
     * 图书种数（未删除）
     */
    private Long bookTypeCount;

    /**
     * 总库存
     */
    private Integer totalStock;

    /**
     * 可借库存
     */
    private Integer availableStock;

    /**
     * 已借出库存（总库存 - 可借库存）
     */
    private Integer borrowedStock;

    /**
     * 分类数量
     */
    private Long categoryCount;

    /**
     * 借阅记录总数
     */
    private Long borrowTotal;

    /**
     * 当前借阅中数量
     */
    private Long borrowingCount;

    /**
     * 当前逾期未还数量
     */
    private Long overdueCount;

    /**
     * 已归还数量
     */
    private Long returnedCount;

    /**
     * 各分类统计
     */
    private List<CategoryStatVO> categoryStats;

    /**
     * 借阅热度排行 Top5
     */
    private List<HotBookVO> hotBooks;

    /**
     * 分类维度统计
     */
    @Data
    public static class CategoryStatVO {
        private Long categoryId;
        private String categoryName;
        private Long bookCount;
        private Integer totalStock;
        private Integer availableStock;
    }

    /**
     * 图书借阅热度
     */
    @Data
    public static class HotBookVO {
        private Long bookId;
        private String bookNo;
        private String title;
        private Long borrowCount;
        private Long borrowingCount;
    }
}
