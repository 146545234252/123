package com.etoak.system.dto;

import lombok.Data;

/**
 * 流式对话用历史消息
 */
@Data
public class ChatHistoryMessage {

    /**
     * user / assistant
     */
    private String role;

    private String content;
}
