package com.etoak.system.vo;

import lombok.Data;

/**
 * 图书 Excel 批量导入结果
 */
@Data
public class BookImportResultVO {

    /**
     * 解析到的数据总行数
     */
    private Integer total;

    /**
     * 成功导入条数
     */
    private Integer successCount;

    /**
     * 失败条数
     */
    private Integer failCount;

    /**
     * 失败明细（第N行：原因）
     */
    private java.util.List<String> errors;
}
