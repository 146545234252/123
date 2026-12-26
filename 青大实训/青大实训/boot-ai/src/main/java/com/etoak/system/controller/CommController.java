package com.etoak.system.controller;

import cn.hutool.core.util.StrUtil;
import com.etoak.exception.CustomException;
import com.etoak.system.dto.ChatHistoryMessage;
import com.etoak.system.dto.ChatStreamRequest;
import com.etoak.system.service.AssistantService;
import com.etoak.system.service.BookService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * AI 对话接口（复用 Spring AI ZhiPuAiChatModel，不重复实现 AI 能力）
 * - GET  /ai/generateStream：原有原始流式接口（Flux<ChatResponse>），兼容旧调用
 * - POST /ai/generateStream：智慧助手使用的 SSE 接口，携带账号、会话ID、历史上下文，
 *   后端按历史上下文组装多轮 Prompt 并逐段返回 {content} 事件
 */
@Slf4j
@RestController
@AllArgsConstructor
public class CommController {

    private static final String SYSTEM_PROMPT =
            "你是 NCT127 客户运营智慧助手，专注于客户运营、客户管理和服务中台场景。"
                    + "请用简洁、专业、可执行的中文回答，必要时给出分点步骤。";

    /**
     * 最多携带的历史消息条数，避免上下文过长与请求体膨胀
     */
    private static final int MAX_HISTORY_MESSAGES = 20;

    private final ZhiPuAiChatModel chatModel;

    private final AssistantService assistantService;

    private final ObjectMapper objectMapper;

    private final BookService bookService;

    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", this.chatModel.call(message));
    }

    /**
     * 原有原始流式接口：直接返回模型 ChatResponse 流
     * 可选携带 account / sessionId / history（history 为 JSON 字符串），兼容历史调用方式
     */
    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message,
                                             @RequestParam(value = "account", required = false) String account,
                                             @RequestParam(value = "sessionId", required = false) Long sessionId,
                                             @RequestParam(value = "history", required = false) String history) {
        validateContext(account, sessionId);
        List<ChatHistoryMessage> historyList = parseHistory(history);
        Prompt prompt = buildPrompt(message, historyList);
        return this.chatModel.stream(prompt);
    }

    /**
     * 智慧助手流式对话接口（SSE）
     * 请求体：{ message, account, sessionId, history: [{role, content}] }
     * 事件：message -> {"content":"..."}；done -> {"done":true}；error -> {"message":"..."}
     */
    @PostMapping(value = "/ai/generateStream",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> generateStream(@RequestBody ChatStreamRequest request) {
        return Flux.defer(() -> {
            if (request == null) {
                throw new CustomException("请求参数不能为空");
            }
            String message = request.getMessage() == null ? "" : request.getMessage().trim();
            if (message.isEmpty()) {
                throw new CustomException("消息不能为空");
            }
            validateContext(request.getAccount(), request.getSessionId());
            Prompt prompt = buildPrompt(message, request.getHistory());

            return this.chatModel.stream(prompt)
                    .map(this::extractText)
                    .filter(text -> text != null && !text.isEmpty())
                    .map(this::contentEvent)
                    .concatWith(Flux.just(doneEvent()));
        }).onErrorResume(e -> {
            String errorMessage = (e instanceof CustomException)
                    ? e.getMessage()
                    : "AI 服务暂时不可用，请稍后重试";
            if (!(e instanceof CustomException)) {
                log.error("AI stream failed: {}", e.getMessage(), e);
            }
            return Flux.just(errorEvent(errorMessage));
        });
    }

    /**
     * 校验会话归属：携带 sessionId 时必须同时携带账号，且会话属于该账号
     */
    private void validateContext(String account, Long sessionId) {
        if (sessionId != null) {
            if (StrUtil.isBlank(account)) {
                throw new CustomException("账号不能为空");
            }
            assistantService.requireOwnedSession(sessionId, account);
        }
    }

    /**
     * 组装多轮上下文 Prompt：系统提示 + 历史消息（截取最近 N 条） + 当前用户消息
     */
    private Prompt buildPrompt(String message, List<ChatHistoryMessage> history) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT));
        // 图书资源只读摘要：仅作为补充系统上下文，不改动会话/消息持久化逻辑
        String bookSummary = loadBookSummary();
        if (StrUtil.isNotBlank(bookSummary)) {
            messages.add(new SystemMessage("以下是图书资源管理系统的实时数据摘要，回答图书、库存、借阅、逾期统计相关问题时必须优先依据该摘要，不要编造数据：\n" + bookSummary));
        }
        if (history != null && !history.isEmpty()) {
            int start = Math.max(0, history.size() - MAX_HISTORY_MESSAGES);
            for (int i = start; i < history.size(); i++) {
                ChatHistoryMessage item = history.get(i);
                if (item == null || StrUtil.isBlank(item.getContent())) {
                    continue;
                }
                String role = item.getRole() == null ? "" : item.getRole().trim().toLowerCase(Locale.ROOT);
                String content = item.getContent().trim();
                if ("assistant".equals(role)) {
                    messages.add(new AssistantMessage(content));
                } else if ("user".equals(role)) {
                    messages.add(new UserMessage(content));
                }
            }
        }
        messages.add(new UserMessage(message));
        return new Prompt(messages);
    }

    /**
     * 加载图书资源实时摘要，失败时降级为空，不影响对话主流程
     */
    private String loadBookSummary() {
        try {
            return bookService.buildAssistantSummary();
        } catch (Exception e) {
            log.warn("加载图书资源摘要失败，跳过注入: {}", e.getMessage());
            return "";
        }
    }

    private List<ChatHistoryMessage> parseHistory(String history) {
        if (StrUtil.isBlank(history)) {
            return new ArrayList<>();
        }
        try {
            List<ChatHistoryMessage> list = objectMapper.readValue(
                    history, new TypeReference<List<ChatHistoryMessage>>() {});
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            throw new CustomException("历史上下文格式不正确");
        }
    }

    private String extractText(ChatResponse response) {
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            return "";
        }
        String text = response.getResult().getOutput().getText();
        return text == null ? "" : text;
    }

    private ServerSentEvent<String> contentEvent(String content) {
        return sseEvent("message", toJson(Map.of("content", content)));
    }

    private ServerSentEvent<String> doneEvent() {
        return sseEvent("done", "{\"done\":true}");
    }

    private ServerSentEvent<String> errorEvent(String message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("message", message);
        return sseEvent("error", toJson(payload));
    }

    private ServerSentEvent<String> sseEvent(String event, String data) {
        return ServerSentEvent.<String>builder()
                .event(event)
                .data(data)
                .build();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            log.error("Serialize SSE payload failed: {}", e.getMessage(), e);
            return "{}";
        }
    }
}
