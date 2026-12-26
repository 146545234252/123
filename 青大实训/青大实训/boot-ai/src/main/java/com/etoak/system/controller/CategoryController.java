package com.etoak.system.controller;

import com.etoak.system.dto.CategoryDTO;
import com.etoak.system.entity.Category;
import com.etoak.system.service.AuthService;
import com.etoak.system.service.CategoryService;
import com.etoak.system.vo.ResultVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 图书分类管理 Controller
 * 查询：登录用户；新增、编辑、删除：仅管理员
 */
@RestController
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private AuthService authService;

    /**
     * 分类列表（登录用户，附带各分类图书种数）
     */
    @GetMapping
    public ResultVO<List<Category>> list(@RequestHeader(value = "X-Username", required = false) String username) {
        authService.requireUser(username);
        return ResultVO.success(categoryService.listAll());
    }

    /**
     * 新增分类（管理员）
     */
    @PostMapping
    public ResultVO<Void> save(@RequestHeader(value = "X-Username", required = false) String username,
                               @Valid @RequestBody CategoryDTO dto) {
        authService.requireAdmin(username);
        categoryService.addCategory(dto);
        return ResultVO.success();
    }

    /**
     * 编辑分类（管理员）
     */
    @PutMapping
    public ResultVO<Void> update(@RequestHeader(value = "X-Username", required = false) String username,
                                 @Valid @RequestBody CategoryDTO dto) {
        authService.requireAdmin(username);
        categoryService.modifyCategory(dto);
        return ResultVO.success();
    }

    /**
     * 删除分类（管理员，逻辑删除）
     */
    @DeleteMapping("/{id}")
    public ResultVO<Void> delete(@RequestHeader(value = "X-Username", required = false) String username,
                                 @PathVariable Long id) {
        authService.requireAdmin(username);
        categoryService.removeCategory(id);
        return ResultVO.success();
    }
}
