package com.etoak.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 图书新增/编辑参数
 */
@Data
public class BookDTO {

    /**
     * 主键：编辑时必传，新增时不传
     */
    private Long id;

    /**
     * 图书编号（唯一）
     */
    @NotBlank(message = "图书编号不能为空")
    @Size(max = 32, message = "图书编号长度不能超过32位")
    private String bookNo;

    /**
     * 书名
     */
    @NotBlank(message = "书名不能为空")
    @Size(max = 128, message = "书名长度不能超过128位")
    private String title;

    /**
     * 作者
     */
    @Size(max = 64, message = "作者长度不能超过64位")
    private String author;

    /**
     * 出版社
     */
    @Size(max = 128, message = "出版社长度不能超过128位")
    private String publisher;

    /**
     * ISBN
     */
    @Size(max = 32, message = "ISBN长度不能超过32位")
    private String isbn;

    /**
     * 分类ID
     */
    @NotNull(message = "请选择图书分类")
    private Long categoryId;

    /**
     * 总库存（编辑时不能小于已借出数量，可借库存由后端自动计算）
     */
    @NotNull(message = "总库存不能为空")
    @Min(value = 0, message = "总库存不能小于0")
    @Max(value = 99999, message = "总库存不能超过99999")
    private Integer totalStock;

    /**
     * 封面地址
     */
    @Size(max = 255, message = "封面地址长度不能超过255位")
    private String cover;

    /**
     * 简介
     */
    @Size(max = 1000, message = "简介长度不能超过1000位")
    private String description;
}
