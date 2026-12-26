package com.etoak.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.etoak.system.entity.BorrowRecord;
import com.etoak.system.entity.User;
import com.etoak.system.vo.PageVO;

/**
 * 借阅 Service 接口
 */
public interface BorrowService extends IService<BorrowRecord> {

    /**
     * 借阅记录分页列表（查询前会刷新逾期标记）
     *
     * @param page        页码
     * @param pageSize    每页条数
     * @param searchField 搜索字段：bookTitle / bookNo / username
     * @param keyword     搜索关键字（模糊）
     * @param status      状态：1-借阅中 2-已归还
     * @param overdue     是否逾期：0-否 1-是
     * @param userId      借阅人ID（普通用户固定传自己，管理员传 null 查看全部）
     * @param bookId      图书ID（精确筛选某本书的借阅记录，可为空）
     */
    PageVO<BorrowRecord> pageList(Integer page, Integer pageSize,
                                  String searchField, String keyword,
                                  Integer status, Integer overdue,
                                  Long userId, Long bookId);

    /**
     * 借阅图书（本人借阅，原子扣减库存，借期 30 天）
     */
    void borrowBook(Long bookId, User currentUser);

    /**
     * 归还图书（管理员可归还任意记录，普通用户仅可归还本人记录）
     */
    void returnBook(Long recordId, User currentUser, boolean admin);
}
