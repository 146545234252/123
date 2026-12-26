package com.etoak.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智慧助手会话
 */
@Data
@TableName("ai_session")
public class AiSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String account;

    private String title;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * 会话消息数量（非数据库字段）
     */
    @TableField(exist = false)
    private Integer messageCount;
}
