package com.etoak.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.etoak.system.dto.BookDTO;
import com.etoak.system.entity.Book;
import com.etoak.system.vo.BookImportResultVO;
import com.etoak.system.vo.BookStatisticsVO;
import com.etoak.system.vo.PageVO;
import org.springframework.web.multipart.MultipartFile;

/**
 * 图书 Service 接口
 */
public interface BookService extends IService<Book> {

    /**
     * 图书分页列表
     *
     * @param page       页码
     * @param pageSize   每页条数
     * @param searchField 搜索字段：title / bookNo / author / isbn
     * @param keyword    搜索关键字（模糊）
     * @param categoryId 分类ID
     * @param stockState 库存状态：1-有可借库存 2-已借完
     */
    PageVO<Book> pageList(Integer page, Integer pageSize,
                          String searchField, String keyword,
                          Long categoryId, Integer stockState);

    /**
     * 图书详情
     */
    Book getDetail(Long id);

    /**
     * 新增图书
     */
    void addBook(BookDTO dto);

    /**
     * 编辑图书（可借库存按已借出数量自动重算）
     */
    void modifyBook(BookDTO dto);

    /**
     * 删除图书（逻辑删除，存在未归还借阅时禁止删除）
     */
    void deleteBook(Long id);

    /**
     * Excel 批量导入图书（行级校验，失败行返回原因）
     */
    BookImportResultVO importExcel(MultipartFile file);

    /**
     * 图书统计
     */
    BookStatisticsVO statistics();

    /**
     * 生成给智慧助手使用的图书资源只读摘要
     */
    String buildAssistantSummary();

    /**
     * 原子扣减可借库存（库存不足抛出业务异常）
     */
    void deductStock(Long bookId);

    /**
     * 归还时回补可借库存
     */
    void restoreStock(Long bookId);
}
