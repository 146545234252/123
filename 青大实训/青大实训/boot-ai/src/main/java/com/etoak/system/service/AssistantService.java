package com.etoak.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.etoak.exception.CustomException;
import com.etoak.system.dto.AiMessageDTO;
import com.etoak.system.entity.AiAccount;
import com.etoak.system.entity.AiMessage;
import com.etoak.system.entity.AiSession;
import com.etoak.system.mapper.AiAccountMapper;
import com.etoak.system.mapper.AiMessageMapper;
import com.etoak.system.mapper.AiSessionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * 智慧助手持久化服务：账号、会话、消息
 * 所有会话/消息读写均校验账号归属，保证不同账号数据隔离
 */
@Service
public class AssistantService {

    private static final String DEFAULT_TITLE = "新对话";
    private static final int MAX_TITLE_LENGTH = 100;
    private static final int AUTO_TITLE_LENGTH = 20;

    @Autowired
    private AiAccountMapper accountMapper;

    @Autowired
    private AiSessionMapper sessionMapper;

    @Autowired
    private AiMessageMapper messageMapper;

    /**
     * 账号列表
     */
    public List<AiAccount> listAccounts() {
        return accountMapper.selectList(
                new LambdaQueryWrapper<AiAccount>().orderByAsc(AiAccount::getId));
    }

    /**
     * 确保账号存在：不存在则创建，存在则直接返回
     */
    public AiAccount ensureAccount(String account, String displayName) {
        String acc = normalizeAccount(account);
        if (acc.isEmpty()) {
            throw new CustomException("账号不能为空");
        }
        if (acc.length() > 64) {
            throw new CustomException("账号长度不能超过64位");
        }
        AiAccount existing = getAccount(acc);
        if (existing != null) {
            return existing;
        }
        String name = StrUtil.isBlank(displayName) ? acc : displayName.trim();
        if (name.length() > 64) {
            name = name.substring(0, 64);
        }
        AiAccount entity = new AiAccount();
        entity.setAccount(acc);
        entity.setDisplayName(name);
        entity.setCreatedAt(LocalDateTime.now());
        try {
            accountMapper.insert(entity);
            return entity;
        } catch (DuplicateKeyException e) {
            // 并发创建同一账号时兜底返回已存在记录
            AiAccount duplicated = getAccount(acc);
            if (duplicated != null) {
                return duplicated;
            }
            throw new CustomException("账号创建失败，请稍后重试");
        }
    }

    /**
     * 创建会话
     */
    public AiSession createSession(String account, String title) {
        String acc = normalizeAccount(account);
        if (acc.isEmpty()) {
            throw new CustomException("账号不能为空");
        }
        // 账号不存在时自动补充，保证登录账号也能直接使用助手
        ensureAccount(acc, null);
        String sessionTitle = StrUtil.isBlank(title) ? DEFAULT_TITLE : title.trim();
        if (sessionTitle.length() > MAX_TITLE_LENGTH) {
            sessionTitle = sessionTitle.substring(0, MAX_TITLE_LENGTH);
        }
        LocalDateTime now = LocalDateTime.now();
        AiSession session = new AiSession();
        session.setAccount(acc);
        session.setTitle(sessionTitle);
        session.setCreatedAt(now);
        session.setUpdatedAt(now);
        sessionMapper.insert(session);
        session.setMessageCount(0);
        return session;
    }

    /**
     * 查询账号下的会话列表（按更新时间倒序）
     */
    public List<AiSession> listSessions(String account) {
        String acc = normalizeAccount(account);
        if (acc.isEmpty()) {
            throw new CustomException("账号不能为空");
        }
        List<AiSession> sessions = sessionMapper.selectList(
                new LambdaQueryWrapper<AiSession>()
                        .eq(AiSession::getAccount, acc)
                        .orderByDesc(AiSession::getUpdatedAt)
                        .orderByDesc(AiSession::getId));
        for (AiSession session : sessions) {
            Long count = messageMapper.selectCount(
                    new LambdaQueryWrapper<AiMessage>().eq(AiMessage::getSessionId, session.getId()));
            session.setMessageCount(count == null ? 0 : Math.toIntExact(count));
        }
        return sessions;
    }

    /**
     * 校验会话存在且属于指定账号
     */
    public AiSession requireOwnedSession(Long sessionId, String account) {
        if (sessionId == null) {
            throw new CustomException("会话ID不能为空");
        }
        String acc = normalizeAccount(account);
        if (acc.isEmpty()) {
            throw new CustomException("账号不能为空");
        }
        AiSession session = sessionMapper.selectById(sessionId);
        if (session == null || !acc.equals(session.getAccount())) {
            throw new CustomException("会话不存在或无权访问");
        }
        return session;
    }

    /**
     * 查询会话消息记录（按时间正序）
     */
    public List<AiMessage> listMessages(Long sessionId, String account) {
        requireOwnedSession(sessionId, account);
        return messageMapper.selectList(
                new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getSessionId, sessionId)
                        .orderByAsc(AiMessage::getId));
    }

    /**
     * 保存一条消息并更新会话的更新时间；首条用户消息自动生成会话标题
     */
    @Transactional(rollbackFor = Exception.class)
    public AiMessage addMessage(Long sessionId, AiMessageDTO dto) {
        if (dto == null) {
            throw new CustomException("消息参数不能为空");
        }
        AiSession session = requireOwnedSession(sessionId, dto.getAccount());
        String role = normalizeRole(dto.getRole());
        String content = dto.getContent();
        if (StrUtil.isBlank(content)) {
            throw new CustomException("消息内容不能为空");
        }
        String status = normalizeStatus(dto.getStatus());
        LocalDateTime now = LocalDateTime.now();

        AiMessage message = new AiMessage();
        message.setSessionId(session.getId());
        message.setAccount(session.getAccount());
        message.setRole(role);
        message.setContent(content);
        message.setStatus(status);
        message.setCreatedAt(now);
        messageMapper.insert(message);

        String title = session.getTitle();
        if ("user".equals(role) && (StrUtil.isBlank(title) || DEFAULT_TITLE.equals(title))) {
            title = buildTitle(content);
        }
        AiSession update = new AiSession();
        update.setId(session.getId());
        update.setTitle(title);
        update.setUpdatedAt(now);
        sessionMapper.updateById(update);
        return message;
    }

    /**
     * 删除会话及其全部消息（校验账号归属）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId, String account) {
        AiSession session = requireOwnedSession(sessionId, account);
        messageMapper.delete(
                new LambdaQueryWrapper<AiMessage>().eq(AiMessage::getSessionId, session.getId()));
        sessionMapper.deleteById(session.getId());
    }

    private AiAccount getAccount(String account) {
        return accountMapper.selectOne(
                new LambdaQueryWrapper<AiAccount>().eq(AiAccount::getAccount, account));
    }

    private String normalizeAccount(String account) {
        return account == null ? "" : account.trim();
    }

    private String normalizeRole(String role) {
        String value = role == null ? "" : role.trim().toLowerCase(Locale.ROOT);
        if (!"user".equals(value) && !"assistant".equals(value)) {
            throw new CustomException("非法的消息角色");
        }
        return value;
    }

    private String normalizeStatus(String status) {
        String value = status == null ? "" : status.trim().toLowerCase(Locale.ROOT);
        if ("stopped".equals(value)) {
            return "stopped";
        }
        return "done";
    }

    private String buildTitle(String content) {
        String singleLine = content.replaceAll("\\s+", " ").trim();
        if (singleLine.length() <= AUTO_TITLE_LENGTH) {
            return singleLine;
        }
        return singleLine.substring(0, AUTO_TITLE_LENGTH) + "…";
    }
}
