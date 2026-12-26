package com.etoak.system.enums;

import lombok.Getter;

/**
 * 借阅状态枚举：1-借阅中 2-已归还
 */
@Getter
public enum BorrowStatusEnum {

    BORROWING(1, "借阅中"),
    RETURNED(2, "已归还");

    /**
     * 状态数字值（存入数据库）
     */
    private final Integer code;

    /**
     * 状态名称（返回前端展示）
     */
    private final String name;

    BorrowStatusEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 根据状态数字值获取状态名称
     */
    public static String getName(Integer code) {
        if (code == null) {
            return "";
        }
        for (BorrowStatusEnum item : values()) {
            if (item.code.equals(code)) {
                return item.name;
            }
        }
        return "未知状态";
    }
}
