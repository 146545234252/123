package com.etoak.system.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * 图书 Excel 导入行（列名与导入模板表头一致）
 */
@Data
public class BookImportDTO {

    @ExcelProperty("图书编号")
    private String bookNo;

    @ExcelProperty("书名")
    private String title;

    @ExcelProperty("作者")
    private String author;

    @ExcelProperty("出版社")
    private String publisher;

    @ExcelProperty("ISBN")
    private String isbn;

    @ExcelProperty("分类")
    private String categoryName;

    /**
     * 以文本读取，便于统一校验数字格式并给出明确行级错误
     */
    @ExcelProperty("总库存")
    private String totalStock;

    @ExcelProperty("简介")
    private String description;
}
