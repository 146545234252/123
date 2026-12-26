package com.etoak.system.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.etoak.exception.CustomException;
import com.etoak.system.entity.User;
import com.etoak.system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录身份与角色校验服务（只读 user 表，不改动用户管理原有业务）
 * 前端登录后通过请求头 X-Username 传递当前账号，由本服务反查 user 表确认身份与角色
 */
@Service
public class AuthService {

    /**
     * 角色：1-管理员 2-商家 3-用户；仅 1 为管理员，2/3 均按普通用户处理
     */
    private static final int ROLE_ADMIN = 1;

    /**
     * 状态：0-禁用
     */
    private static final int STATUS_DISABLE = 0;

    @Autowired
    private UserMapper userMapper;

    /**
     * 校验登录态并返回当前用户，未登录/不存在/已禁用均抛出业务异常
     */
    public User requireUser(String username) {
        if (StrUtil.isBlank(username)) {
            throw new CustomException("请先登录");
        }
        String name = decodeUsername(username);
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, name));
        if (user == null) {
            throw new CustomException("登录状态已失效，请重新登录");
        }
        if (user.getStatus() != null && user.getStatus() == STATUS_DISABLE) {
            throw new CustomException("账号已被禁用，请联系管理员");
        }
        return user;
    }

    /**
     * 校验管理员身份，非管理员抛出无权限异常
     */
    public User requireAdmin(String username) {
        User user = requireUser(username);
        if (!isAdmin(user)) {
            throw new CustomException("无权限执行该操作，仅管理员可操作");
        }
        return user;
    }

    /**
     * 是否为管理员
     */
    public boolean isAdmin(User user) {
        return user != null && user.getRole() != null && user.getRole() == ROLE_ADMIN;
    }

    /**
     * 请求头 X-Username 由前端使用 encodeURIComponent 编码（兼容中文用户名），此处还原
     */
    private String decodeUsername(String raw) {
        String value = raw.trim();
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8).trim();
        } catch (IllegalArgumentException e) {
            return value;
        }
    }
}
