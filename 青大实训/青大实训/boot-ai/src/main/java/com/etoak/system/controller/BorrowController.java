package com.etoak.system.controller;

import com.etoak.system.dto.BorrowDTO;
import com.etoak.system.entity.BorrowRecord;
import com.etoak.system.entity.User;
import com.etoak.system.service.AuthService;
import com.etoak.system.service.BorrowService;
import com.etoak.system.vo.PageVO;
import com.etoak.system.vo.ResultVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 图书借阅 Controller
 * 借阅：登录用户均可（借给自己）；借阅记录：管理员看全部，普通用户仅看自己的；归还：管理员任意，普通用户仅本人记录
 */
@RestController
@RequestMapping("/borrow")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    @Autowired
    private AuthService authService;

    /**
     * 借阅记录分页列表
     */
    @GetMapping
    public ResultVO<PageVO<BorrowRecord>> list(@RequestHeader(value = "X-Username", required = false) String username,
                                               @RequestParam(defaultValue = "1") Integer page,
                                               @RequestParam(defaultValue = "10") Integer pageSize,
                                               String searchField,
                                               String keyword,
                                               Integer status,
                                               Integer overdue,
                                               Long bookId) {
        User currentUser = authService.requireUser(username);
        // 管理员查看全部；普通用户强制只看自己的借阅记录
        Long userId = authService.isAdmin(currentUser) ? null : currentUser.getId().longValue();
        PageVO<BorrowRecord> pageVO = borrowService.pageList(page, pageSize, searchField, keyword, status, overdue, userId, bookId);
        return ResultVO.success(pageVO);
    }

    /**
     * 借阅图书（登录用户，本人借阅）
     */
    @PostMapping
    public ResultVO<Void> borrow(@RequestHeader(value = "X-Username", required = false) String username,
                                 @Valid @RequestBody BorrowDTO dto) {
        User currentUser = authService.requireUser(username);
        borrowService.borrowBook(dto.getBookId(), currentUser);
        return ResultVO.success();
    }

    /**
     * 归还图书
     */
    @PutMapping("/{id}/return")
    public ResultVO<Void> returnBook(@RequestHeader(value = "X-Username", required = false) String username,
                                     @PathVariable Long id) {
        User currentUser = authService.requireUser(username);
        borrowService.returnBook(id, currentUser, authService.isAdmin(currentUser));
        return ResultVO.success();
    }
}
