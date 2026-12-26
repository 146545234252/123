package com.etoak.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.etoak.system.entity.Book;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 图书 Mapper
 */
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 原子扣减可借库存：仅当 available_stock > 0 时成功，防止并发超借
     *
     * @return 受影响行数，0 表示库存不足
     */
    @Update("UPDATE book SET available_stock = available_stock - 1 " +
            "WHERE id = #{id} AND deleted = 0 AND available_stock > 0")
    int deductStock(@Param("id") Long id);

    /**
     * 归还时回补可借库存：不超过总库存
     */
    @Update("UPDATE book SET available_stock = available_stock + 1 " +
            "WHERE id = #{id} AND deleted = 0 AND available_stock < total_stock")
    int restoreStock(@Param("id") Long id);
}
