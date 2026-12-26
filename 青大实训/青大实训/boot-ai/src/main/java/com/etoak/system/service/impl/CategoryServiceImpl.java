package com.etoak.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.etoak.exception.CustomException;
import com.etoak.system.dto.CategoryDTO;
import com.etoak.system.entity.Book;
import com.etoak.system.entity.Category;
import com.etoak.system.mapper.BookMapper;
import com.etoak.system.mapper.CategoryMapper;
import com.etoak.system.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 图书分类 Service 实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private BookMapper bookMapper;

    @Override
    public List<Category> listAll() {
        List<Category> categories = this.list(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));

        // 统计各分类下的图书种数（逻辑删除的图书自动排除）
        Map<Long, Long> countMap = bookMapper.selectList(new LambdaQueryWrapper<Book>().select(Book::getCategoryId))
                .stream()
                .filter(book -> book.getCategoryId() != null)
                .collect(Collectors.groupingBy(Book::getCategoryId, Collectors.counting()));
        categories.forEach(category -> category.setBookCount(countMap.getOrDefault(category.getId(), 0L)));
        return categories;
    }

    @Override
    public void addCategory(CategoryDTO dto) {
        String name = dto.getName().trim();
        if (nameExists(name, null)) {
            throw new CustomException("分类名称「" + name + "」已存在");
        }
        Category category = new Category();
        category.setName(name);
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        try {
            this.save(category);
        } catch (DuplicateKeyException e) {
            throw new CustomException("分类名称「" + name + "」已存在");
        }
    }

    @Override
    public void modifyCategory(CategoryDTO dto) {
        if (dto.getId() == null) {
            throw new CustomException("分类id不能为空");
        }
        Category dbCategory = this.getById(dto.getId());
        if (dbCategory == null) {
            throw new CustomException("分类不存在或已被删除");
        }
        String name = dto.getName().trim();
        if (nameExists(name, dto.getId())) {
            throw new CustomException("分类名称「" + name + "」已存在");
        }
        Category update = new Category();
        update.setId(dto.getId());
        update.setName(name);
        update.setSort(dto.getSort() == null ? 0 : dto.getSort());
        try {
            this.updateById(update);
        } catch (DuplicateKeyException e) {
            throw new CustomException("分类名称「" + name + "」已存在");
        }
    }

    @Override
    public void removeCategory(Long id) {
        if (id == null) {
            throw new CustomException("分类id不能为空");
        }
        Category dbCategory = this.getById(id);
        if (dbCategory == null) {
            throw new CustomException("分类不存在或已被删除");
        }
        Long bookCount = bookMapper.selectCount(new LambdaQueryWrapper<Book>().eq(Book::getCategoryId, id));
        if (bookCount != null && bookCount > 0) {
            throw new CustomException("该分类下存在 " + bookCount + " 种图书，请先调整或删除图书后再删除分类");
        }
        this.removeById(id);
    }

    /**
     * 分类名称是否重复（逻辑删除的分类不参与判重）
     */
    private boolean nameExists(String name, Long excludeId) {
        if (StrUtil.isBlank(name)) {
            return false;
        }
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>().eq(Category::getName, name);
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        Long count = this.baseMapper.selectCount(wrapper);
        return count != null && count > 0;
    }
}
