package com.etoak.system.controller;

import com.alibaba.excel.EasyExcel;
import com.etoak.system.dto.BookDTO;
import com.etoak.system.dto.BookImportDTO;
import com.etoak.system.entity.Book;
import com.etoak.system.service.AuthService;
import com.etoak.system.service.BookService;
import com.etoak.system.vo.BookImportResultVO;
import com.etoak.system.vo.BookStatisticsVO;
import com.etoak.system.vo.PageVO;
import com.etoak.system.vo.ResultVO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

/**
 * 图书管理 Controller
 * 查询类接口：登录用户均可访问；新增、编辑、删除、导入：仅管理员可操作
 * 当前登录账号通过请求头 X-Username 传递，由 AuthService 反查 user 表校验
 */
@RestController
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private AuthService authService;

    /**
     * 图书分页列表（登录用户）
     */
    @GetMapping
    public ResultVO<PageVO<Book>> list(@RequestHeader(value = "X-Username", required = false) String username,
                                       @RequestParam(defaultValue = "1") Integer page,
                                       @RequestParam(defaultValue = "10") Integer pageSize,
                                       String searchField,
                                       String keyword,
                                       Long categoryId,
                                       Integer stockState) {
        authService.requireUser(username);
        PageVO<Book> pageVO = bookService.pageList(page, pageSize, searchField, keyword, categoryId, stockState);
        return ResultVO.success(pageVO);
    }

    /**
     * 图书统计（登录用户）
     */
    @GetMapping("/statistics")
    public ResultVO<BookStatisticsVO> statistics(@RequestHeader(value = "X-Username", required = false) String username) {
        authService.requireUser(username);
        return ResultVO.success(bookService.statistics());
    }

    /**
     * 图书详情（登录用户）
     */
    @GetMapping("/{id}")
    public ResultVO<Book> detail(@RequestHeader(value = "X-Username", required = false) String username,
                                 @PathVariable Long id) {
        authService.requireUser(username);
        return ResultVO.success(bookService.getDetail(id));
    }

    /**
     * 新增图书（管理员）
     */
    @PostMapping
    public ResultVO<Void> save(@RequestHeader(value = "X-Username", required = false) String username,
                               @Valid @RequestBody BookDTO dto) {
        authService.requireAdmin(username);
        bookService.addBook(dto);
        return ResultVO.success();
    }

    /**
     * 编辑图书（管理员）
     */
    @PutMapping
    public ResultVO<Void> update(@RequestHeader(value = "X-Username", required = false) String username,
                                 @Valid @RequestBody BookDTO dto) {
        authService.requireAdmin(username);
        bookService.modifyBook(dto);
        return ResultVO.success();
    }

    /**
     * 删除图书（管理员，逻辑删除）
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@RequestHeader(value = "X-Username", required = false) String username,
                                 @PathVariable Long id) {
        authService.requireAdmin(username);
        bookService.deleteBook(id);
        return ResultVO.success();
    }

    /**
     * Excel 批量导入图书（管理员）
     */
    @PostMapping("/import")
    public ResultVO<BookImportResultVO> importExcel(@RequestHeader(value = "X-Username", required = false) String username,
                                                    MultipartFile file) {
        authService.requireAdmin(username);
        return ResultVO.success(bookService.importExcel(file));
    }

    /**
     * 下载图书导入模板（管理员）
     */
    @GetMapping("/import-template")
    public void downloadTemplate(@RequestHeader(value = "X-Username", required = false) String username,
                                 HttpServletResponse response) throws IOException {
        authService.requireAdmin(username);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("图书导入模板.xlsx", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName);
        // 仅写入表头，数据行由用户填写
        EasyExcel.write(response.getOutputStream(), BookImportDTO.class)
                .sheet("图书导入")
                .doWrite(Collections.emptyList());
    }
}
