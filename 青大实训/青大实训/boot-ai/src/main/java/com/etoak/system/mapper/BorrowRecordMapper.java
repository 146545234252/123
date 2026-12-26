package com.etoak.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.etoak.system.entity.BorrowRecord;
import org.apache.ibatis.annotations.Update;

/**
 * 借阅记录 Mapper
 */
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 批量标记逾期：未归还且已过应还时间的记录 overdue 置为 1
     */
    @Update("UPDATE borrow_record SET overdue = 1 " +
            "WHERE status = 1 AND overdue = 0 AND due_time < NOW()")
    int markOverdue();
}
