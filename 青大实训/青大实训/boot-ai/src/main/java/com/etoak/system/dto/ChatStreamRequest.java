package com.etoak.system.dto;

import lombok.Data;

import java.util.List;

/**
 * 智慧助手流式对话请求
 */
@Data
public class ChatStreamRequest {

    /**
     * 当前用户输入
     */
    private String message;

    /**
     * 当前账号
     */
    private String account;

    /**
     * 当前会话 ID
     */
    private Long sessionId;

    /**
     * 历史上下文（按时间正序），前端只传递已完成的历史消息
     */
    private List<ChatHistoryMessage> history;
}
