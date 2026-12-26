package com.etoak.system.controller;

import com.etoak.exception.CustomException;
import com.etoak.system.dto.LoginDTO;
import com.etoak.system.dto.RegisterDTO;
import com.etoak.system.dto.UserDTO;
import com.etoak.system.entity.User;
import com.etoak.system.enums.RoleEnum;
import com.etoak.system.service.AuthService;
import com.etoak.system.service.UserService;
import com.etoak.system.vo.PageVO;
import com.etoak.system.vo.ResultVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理 Controller
 * 统一返回 ResultVO，业务异常抛出 CustomException 由全局异常处理器处理
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserService userService;

    @Autowired
    AuthService authService;

    /**
     * 用户分页列表（仅管理员；支持用户名、真实姓名模糊查询，角色、状态精确查询）
     */
    @GetMapping
    public ResultVO<PageVO<User>> list(@RequestHeader(value = "X-Username", required = false) String currentUser,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       String username,
                                       String realname,
                                       Integer role,
                                       Integer status) {
        authService.requireAdmin(currentUser);
        PageVO<User> pageVO = userService.pageList(page, pageSize, username, realname, role, status);
        return ResultVO.success(pageVO);
    }

    /**
     * 用户名重复校验：true=已存在，false=可使用（仅管理员，供用户管理弹窗使用）
     */
    @GetMapping("/check")
    public ResultVO<Boolean> checkUsername(@RequestHeader(value = "X-Username", required = false) String currentUser,
                                           String username) {
        authService.requireAdmin(currentUser);
        if (username == null || username.trim().isEmpty()) {
            return ResultVO.failed("用户名不能为空");
        }
        return ResultVO.success(userService.usernameExists(username.trim()));
    }

    /**
     * 根据id查询用户详情（仅管理员）
     */
    @GetMapping("/{id}")
    public ResultVO<User> detail(@RequestHeader(value = "X-Username", required = false) String currentUser,
                                 @PathVariable Integer id) {
        authService.requireAdmin(currentUser);
        User user = userService.getById(id);
        if (user == null) {
            throw new CustomException("用户不存在或已被删除");
        }
        user.setRoleName(RoleEnum.getName(user.getRole()));
        return ResultVO.success(user);
    }

    /**
     * 新增用户（仅管理员）
     */
    @PostMapping
    public ResultVO<Void> save(@RequestHeader(value = "X-Username", required = false) String currentUser,
                               @Valid @RequestBody UserDTO dto) {
        authService.requireAdmin(currentUser);
        userService.addUser(dto);
        return ResultVO.success();
    }

    /**
     * 编辑用户（仅管理员，密码留空表示不修改）
     */
    @PutMapping
    public ResultVO<Void> update(@RequestHeader(value = "X-Username", required = false) String currentUser,
                                 @Valid @RequestBody UserDTO dto) {
        authService.requireAdmin(currentUser);
        userService.modifyUser(dto);
        return ResultVO.success();
    }

    /**
     * 修改用户状态：0-禁用 1-启用（仅管理员）
     */
    @PutMapping("/{id}/status/{status}")
    public ResultVO<Void> updateStatus(@RequestHeader(value = "X-Username", required = false) String currentUser,
                                       @PathVariable Integer id, @PathVariable Integer status) {
        authService.requireAdmin(currentUser);
        userService.changeStatus(id, status);
        return ResultVO.success();
    }

    /**
     * 删除用户（仅管理员）
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@RequestHeader(value = "X-Username", required = false) String currentUser,
                                 @PathVariable Integer id) {
        authService.requireAdmin(currentUser);
        if (id == null) {
            return ResultVO.failed("id不能为空");
        }
        User user = userService.getById(id);
        if (user == null) {
            throw new CustomException("用户不存在或已被删除");
        }
        userService.removeById(id);
        return ResultVO.success();
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResultVO<Void> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return ResultVO.success();
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResultVO<User> login(@Valid @RequestBody LoginDTO dto) {
        User user = userService.login(dto.getUsername().trim(), dto.getPassword());
        return ResultVO.success(user);
    }
}
