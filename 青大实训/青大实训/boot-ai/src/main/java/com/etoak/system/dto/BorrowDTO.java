package com.etoak.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 借阅图书参数
 */
@Data
public class BorrowDTO {

    /**
     * 图书ID
     */
    @NotNull(message = "图书id不能为空")
    private Long bookId;
}
