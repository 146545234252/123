package com.etoak.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智慧助手账号
 */
@Data
@TableName("ai_account")
public class AiAccount {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String account;

    private String displayName;

    private LocalDateTime createdAt;
}
