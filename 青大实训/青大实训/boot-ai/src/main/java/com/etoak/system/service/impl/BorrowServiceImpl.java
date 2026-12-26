package com.etoak.system.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.etoak.exception.CustomException;
import com.etoak.system.entity.Book;
import com.etoak.system.entity.BorrowRecord;
import com.etoak.system.entity.User;
import com.etoak.system.enums.BorrowStatusEnum;
import com.etoak.system.mapper.BorrowRecordMapper;
import com.etoak.system.service.BookService;
import com.etoak.system.service.BorrowService;
import com.etoak.system.vo.PageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 借阅 Service 实现类
 */
@Service
public class BorrowServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowService {

    /**
     * 默认借期（天）
     */
    private static final int BORROW_DAYS = 30;

    @Autowired
    private BookService bookService;

    @Override
    public PageVO<BorrowRecord> pageList(Integer page, Integer pageSize,
                                         String searchField, String keyword,
                                         Integer status, Integer overdue,
                                         Long userId, Long bookId) {
        // 查询前刷新逾期标记：未归还且已过应还时间
        this.baseMapper.markOverdue();

        int pageNum = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;

        Page<BorrowRecord> pageObj = new Page<>(pageNum, size);
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userId != null, BorrowRecord::getUserId, userId)
                .eq(bookId != null, BorrowRecord::getBookId, bookId);
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            String field = StrUtil.isBlank(searchField) ? "bookTitle" : searchField.trim();
            switch (field) {
                case "bookNo" -> queryWrapper.like(BorrowRecord::getBookNo, kw);
                case "username" -> queryWrapper.like(BorrowRecord::getUsername, kw);
                default -> queryWrapper.like(BorrowRecord::getBookTitle, kw);
            }
        }
        queryWrapper.eq(status != null, BorrowRecord::getStatus, status)
                .eq(overdue != null, BorrowRecord::getOverdue, overdue)
                .orderByDesc(BorrowRecord::getId);

        this.page(pageObj, queryWrapper);
        LocalDateTime now = LocalDateTime.now();
        pageObj.getRecords().forEach(record -> record.setOverdueDays(calcOverdueDays(record, now)));

        PageVO<BorrowRecord> pageVO = new PageVO<>();
        pageVO.setPage(pageNum);
        pageVO.setPageSize(size);
        pageVO.setTotal(pageObj.getTotal());
        pageVO.setRows(pageObj.getRecords());
        return pageVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void borrowBook(Long bookId, User currentUser) {
        if (bookId == null) {
            throw new CustomException("图书id不能为空");
        }
        if (currentUser == null || currentUser.getId() == null) {
            throw new CustomException("请先登录");
        }
        Book book = bookService.getById(bookId);
        if (book == null) {
            throw new CustomException("图书不存在或已被删除");
        }
        // 原子条件更新扣减库存，并发下库存不足会抛异常并回滚整个借阅事务
        bookService.deductStock(bookId);

        LocalDateTime now = LocalDateTime.now();
        BorrowRecord record = new BorrowRecord();
        record.setBookId(book.getId());
        record.setBookNo(book.getBookNo());
        record.setBookTitle(book.getTitle());
        record.setUserId(currentUser.getId().longValue());
        record.setUsername(currentUser.getUsername());
        record.setBorrowTime(now);
        record.setDueTime(now.plusDays(BORROW_DAYS));
        record.setStatus(BorrowStatusEnum.BORROWING.getCode());
        record.setOverdue(0);
        this.save(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void returnBook(Long recordId, User currentUser, boolean admin) {
        if (recordId == null) {
            throw new CustomException("借阅记录id不能为空");
        }
        BorrowRecord record = this.getById(recordId);
        if (record == null) {
            throw new CustomException("借阅记录不存在");
        }
        if (!BorrowStatusEnum.BORROWING.getCode().equals(record.getStatus())) {
            throw new CustomException("该借阅记录已归还");
        }
        if (!admin && (currentUser == null || record.getUserId() == null
                || !record.getUserId().equals(currentUser.getId().longValue()))) {
            throw new CustomException("无权归还他人的借阅记录");
        }

        LocalDateTime now = LocalDateTime.now();
        boolean overdueFlag = record.getDueTime() != null && record.getDueTime().isBefore(now);
        int overdueValue = (overdueFlag || Integer.valueOf(1).equals(record.getOverdue())) ? 1 : 0;

        // 条件更新：仅当记录仍为借阅中时才更新，防止并发重复归还
        LambdaUpdateWrapper<BorrowRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(BorrowRecord::getId, recordId)
                .eq(BorrowRecord::getStatus, BorrowStatusEnum.BORROWING.getCode())
                .set(BorrowRecord::getStatus, BorrowStatusEnum.RETURNED.getCode())
                .set(BorrowRecord::getReturnTime, now)
                .set(BorrowRecord::getOverdue, overdueValue)
                .set(BorrowRecord::getUpdateTime, now);
        boolean updated = this.update(updateWrapper);
        if (!updated) {
            throw new CustomException("该借阅记录已归还");
        }
        // 回补可借库存
        bookService.restoreStock(record.getBookId());
    }

    /**
     * 计算逾期天数（未逾期为 0；逾期不足一天按 1 天计）
     */
    private int calcOverdueDays(BorrowRecord record, LocalDateTime now) {
        if (!Integer.valueOf(1).equals(record.getOverdue()) || record.getDueTime() == null) {
            return 0;
        }
        LocalDateTime end = BorrowStatusEnum.BORROWING.getCode().equals(record.getStatus())
                ? now
                : (record.getReturnTime() != null ? record.getReturnTime() : now);
        if (!end.isAfter(record.getDueTime())) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(record.getDueTime(), end);
        return (int) Math.max(1, days);
    }
}
