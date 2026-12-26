package com.etoak.system.controller;

import com.etoak.system.dto.AiAccountDTO;
import com.etoak.system.dto.AiMessageDTO;
import com.etoak.system.dto.AiSessionDTO;
import com.etoak.system.entity.AiAccount;
import com.etoak.system.entity.AiMessage;
import com.etoak.system.entity.AiSession;
import com.etoak.system.service.AssistantService;
import com.etoak.system.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 智慧助手：账号、会话、消息持久化接口
 * 所有会话与消息查询均携带账号并校验归属，实现账号间数据隔离
 */
@RestController
@RequestMapping("/assistant")
public class AssistantController {

    @Autowired
    private AssistantService assistantService;

    /**
     * 账号列表
     */
    @GetMapping("/accounts")
    public ResultVO<List<AiAccount>> listAccounts() {
        return ResultVO.success(assistantService.listAccounts());
    }

    /**
     * 创建/确保账号存在（例如登录账号首次进入助手）
     */
    @PostMapping("/accounts")
    public ResultVO<AiAccount> ensureAccount(@RequestBody AiAccountDTO dto) {
        return ResultVO.success(assistantService.ensureAccount(dto.getAccount(), dto.getDisplayName()));
    }

    /**
     * 账号下的会话列表
     */
    @GetMapping("/sessions")
    public ResultVO<List<AiSession>> listSessions(@RequestParam("account") String account) {
        return ResultVO.success(assistantService.listSessions(account));
    }

    /**
     * 新建会话
     */
    @PostMapping("/sessions")
    public ResultVO<AiSession> createSession(@RequestBody AiSessionDTO dto) {
        return ResultVO.success(assistantService.createSession(dto.getAccount(), dto.getTitle()));
    }

    /**
     * 会话历史消息
     */
    @GetMapping("/sessions/{id}/messages")
    public ResultVO<List<AiMessage>> listMessages(@PathVariable("id") Long id,
                                                 @RequestParam("account") String account) {
        return ResultVO.success(assistantService.listMessages(id, account));
    }

    /**
     * 保存消息（用户消息 / 助手回复 / 停止后的部分回复）
     */
    @PostMapping("/sessions/{id}/messages")
    public ResultVO<AiMessage> addMessage(@PathVariable("id") Long id,
                                         @RequestBody AiMessageDTO dto) {
        return ResultVO.success(assistantService.addMessage(id, dto));
    }

    /**
     * 删除会话及其消息
     */
    @DeleteMapping("/sessions/{id}")
    public ResultVO<Void> deleteSession(@PathVariable("id") Long id,
                                        @RequestParam("account") String account) {
        assistantService.deleteSession(id, account);
        return ResultVO.success();
    }
}
