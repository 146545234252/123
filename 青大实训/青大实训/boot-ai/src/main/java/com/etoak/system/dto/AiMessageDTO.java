package com.etoak.system.dto;

import lombok.Data;

/**
 * 保存消息请求
 */
@Data
public class AiMessageDTO {

    private String account;

    /**
     * user / assistant
     */
    private String role;

    private String content;

    /**
     * done / stopped，默认 done
     */
    private String status;
}
