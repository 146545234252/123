package com.etoak.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.etoak.system.dto.CategoryDTO;
import com.etoak.system.entity.Category;

import java.util.List;

/**
 * 图书分类 Service 接口
 */
public interface CategoryService extends IService<Category> {

    /**
     * 查询全部分类（按 sort 升序），附带各分类下的图书种数
     */
    List<Category> listAll();

    /**
     * 新增分类
     */
    void addCategory(CategoryDTO dto);

    /**
     * 编辑分类
     */
    void modifyCategory(CategoryDTO dto);

    /**
     * 删除分类（逻辑删除，分类下存在图书时禁止删除）
     */
    void removeCategory(Long id);
}
