package com.etoak.system.service.impl;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.etoak.exception.CustomException;
import com.etoak.system.dto.BookDTO;
import com.etoak.system.dto.BookImportDTO;
import com.etoak.system.entity.Book;
import com.etoak.system.entity.BorrowRecord;
import com.etoak.system.entity.Category;
import com.etoak.system.enums.BorrowStatusEnum;
import com.etoak.system.mapper.BookMapper;
import com.etoak.system.mapper.BorrowRecordMapper;
import com.etoak.system.mapper.CategoryMapper;
import com.etoak.system.service.BookService;
import com.etoak.system.vo.BookImportResultVO;
import com.etoak.system.vo.BookStatisticsVO;
import com.etoak.system.vo.PageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 图书 Service 实现类
 */
@Slf4j
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    /**
     * 单次 Excel 导入最大行数
     */
    private static final int MAX_IMPORT_ROWS = 2000;

    /**
     * 助手摘要最大字符数，避免 Prompt 过长
     */
    private static final int MAX_SUMMARY_LENGTH = 1500;

    private static final DateTimeFormatter SUMMARY_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    @Override
    public PageVO<Book> pageList(Integer page, Integer pageSize,
                                 String searchField, String keyword,
                                 Long categoryId, Integer stockState) {
        int pageNum = (page == null || page < 1) ? 1 : page;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;

        Page<Book> pageObj = new Page<>(pageNum, size);
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            String kw = keyword.trim();
            String field = StrUtil.isBlank(searchField) ? "title" : searchField.trim();
            switch (field) {
                case "bookNo" -> queryWrapper.like(Book::getBookNo, kw);
                case "author" -> queryWrapper.like(Book::getAuthor, kw);
                case "isbn" -> queryWrapper.like(Book::getIsbn, kw);
                default -> queryWrapper.like(Book::getTitle, kw);
            }
        }
        queryWrapper.eq(categoryId != null, Book::getCategoryId, categoryId);
        if (stockState != null) {
            if (stockState == 1) {
                queryWrapper.gt(Book::getAvailableStock, 0);
            } else if (stockState == 2) {
                queryWrapper.eq(Book::getAvailableStock, 0);
            }
        }
        queryWrapper.orderByDesc(Book::getId);

        this.page(pageObj, queryWrapper);
        fillCategoryName(pageObj.getRecords());

        PageVO<Book> pageVO = new PageVO<>();
        pageVO.setPage(pageNum);
        pageVO.setPageSize(size);
        pageVO.setTotal(pageObj.getTotal());
        pageVO.setRows(pageObj.getRecords());
        return pageVO;
    }

    @Override
    public Book getDetail(Long id) {
        if (id == null) {
            throw new CustomException("图书id不能为空");
        }
        Book book = this.getById(id);
        if (book == null) {
            throw new CustomException("图书不存在或已被删除");
        }
        fillCategoryName(Collections.singletonList(book));
        return book;
    }

    @Override
    public void addBook(BookDTO dto) {
        String bookNo = dto.getBookNo().trim();
        checkCategory(dto.getCategoryId());
        if (findByBookNo(bookNo) != null) {
            throw new CustomException("图书编号「" + bookNo + "」已存在");
        }

        Book book = new Book();
        book.setBookNo(bookNo);
        book.setTitle(dto.getTitle().trim());
        book.setAuthor(trimToEmpty(dto.getAuthor()));
        book.setPublisher(trimToEmpty(dto.getPublisher()));
        book.setIsbn(trimToEmpty(dto.getIsbn()));
        book.setCategoryId(dto.getCategoryId());
        book.setTotalStock(dto.getTotalStock());
        book.setAvailableStock(dto.getTotalStock());
        book.setCover(trimToEmpty(dto.getCover()));
        book.setDescription(trimToEmpty(dto.getDescription()));
        try {
            this.save(book);
        } catch (DuplicateKeyException e) {
            throw new CustomException("图书编号「" + bookNo + "」已存在（含已删除图书）");
        }
    }

    @Override
    public void modifyBook(BookDTO dto) {
        if (dto.getId() == null) {
            throw new CustomException("图书id不能为空");
        }
        Book dbBook = this.getById(dto.getId());
        if (dbBook == null) {
            throw new CustomException("图书不存在或已被删除");
        }
        String bookNo = dto.getBookNo().trim();
        checkCategory(dto.getCategoryId());
        Book sameNoBook = findByBookNo(bookNo);
        if (sameNoBook != null && !sameNoBook.getId().equals(dto.getId())) {
            throw new CustomException("图书编号「" + bookNo + "」已存在");
        }

        // 已借出数量 = 旧总库存 - 旧可借库存；新总库存不得小于已借出数量
        int oldTotal = dbBook.getTotalStock() == null ? 0 : dbBook.getTotalStock();
        int oldAvailable = dbBook.getAvailableStock() == null ? 0 : dbBook.getAvailableStock();
        int borrowed = Math.max(0, oldTotal - oldAvailable);
        int newTotal = dto.getTotalStock();
        if (newTotal < borrowed) {
            throw new CustomException("总库存不能小于当前已借出数量（" + borrowed + " 册）");
        }

        Book update = new Book();
        update.setId(dto.getId());
        update.setBookNo(bookNo);
        update.setTitle(dto.getTitle().trim());
        update.setAuthor(trimToEmpty(dto.getAuthor()));
        update.setPublisher(trimToEmpty(dto.getPublisher()));
        update.setIsbn(trimToEmpty(dto.getIsbn()));
        update.setCategoryId(dto.getCategoryId());
        update.setTotalStock(newTotal);
        update.setAvailableStock(newTotal - borrowed);
        update.setCover(trimToEmpty(dto.getCover()));
        update.setDescription(trimToEmpty(dto.getDescription()));
        try {
            this.updateById(update);
        } catch (DuplicateKeyException e) {
            throw new CustomException("图书编号「" + bookNo + "」已存在（含已删除图书）");
        }
    }

    @Override
    public void deleteBook(Long id) {
        if (id == null) {
            throw new CustomException("图书id不能为空");
        }
        Book book = this.getById(id);
        if (book == null) {
            throw new CustomException("图书不存在或已被删除");
        }
        Long activeCount = borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getBookId, id)
                .eq(BorrowRecord::getStatus, BorrowStatusEnum.BORROWING.getCode()));
        if (activeCount != null && activeCount > 0) {
            throw new CustomException("该图书存在 " + activeCount + " 条未归还的借阅记录，无法删除");
        }
        this.removeById(id);
    }

    @Override
    public BookImportResultVO importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new CustomException("导入文件不能为空");
        }
        String suffix = FileNameUtil.getSuffix(file.getOriginalFilename());
        if (!"xlsx".equalsIgnoreCase(suffix) && !"xls".equalsIgnoreCase(suffix)) {
            throw new CustomException("仅支持 xls、xlsx 格式的 Excel 文件");
        }

        // 分类名称 -> 分类ID（仅未删除分类）
        Map<String, Long> categoryMap = new HashMap<>();
        categoryMapper.selectList(new LambdaQueryWrapper<Category>())
                .forEach(category -> categoryMap.put(category.getName().trim(), category.getId()));
        // 已存在（未删除）的图书编号，用于行级查重提示
        Set<String> existingNos = this.list().stream().map(Book::getBookNo).collect(Collectors.toSet());

        List<ImportItem> validItems = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Set<String> fileNos = new HashSet<>();
        int[] rowCounter = {0};
        boolean[] overflow = {false};

        try {
            EasyExcel.read(file.getInputStream(), BookImportDTO.class, new AnalysisEventListener<BookImportDTO>() {
                @Override
                public void invoke(BookImportDTO row, AnalysisContext context) {
                    if (row == null || isBlankRow(row)) {
                        return;
                    }
                    int rowNum = context.readRowHolder().getRowIndex() + 1;
                    if (overflow[0]) {
                        return;
                    }
                    rowCounter[0]++;
                    if (rowCounter[0] > MAX_IMPORT_ROWS) {
                        overflow[0] = true;
                        errors.add("第" + rowNum + "行：单次最多导入 " + MAX_IMPORT_ROWS + " 条，后续行已忽略");
                        return;
                    }
                    Book book = new Book();
                    String error = buildImportBook(row, categoryMap, existingNos, fileNos, book);
                    if (error != null) {
                        errors.add("第" + rowNum + "行：" + error);
                    } else {
                        validItems.add(new ImportItem(rowNum, book));
                    }
                }

                @Override
                public void doAfterAllAnalysed(AnalysisContext context) {
                    // 读取完成，无需额外处理
                }
            }).sheet().doRead();
        } catch (IOException e) {
            throw new CustomException("导入文件读取失败，请检查文件是否损坏");
        } catch (CustomException e) {
            throw e;
        } catch (Exception e) {
            log.error("图书导入解析失败: {}", e.getMessage(), e);
            throw new CustomException("导入文件解析失败，请使用模板文件重新导入");
        }

        if (rowCounter[0] == 0) {
            throw new CustomException("导入文件中没有有效数据");
        }

        int successCount = 0;
        for (ImportItem item : validItems) {
            try {
                this.save(item.book);
                successCount++;
            } catch (DuplicateKeyException e) {
                // 编号被逻辑删除的历史图书占用，唯一键冲突
                errors.add("第" + item.rowNum + "行：图书编号「" + item.book.getBookNo() + "」已存在（含已删除图书）");
            }
        }

        BookImportResultVO result = new BookImportResultVO();
        result.setTotal(rowCounter[0]);
        result.setSuccessCount(successCount);
        result.setFailCount(rowCounter[0] - successCount);
        result.setErrors(errors);
        return result;
    }

    public BookStatisticsVO buildStatistics() {
        // 先刷新逾期标记，保证统计口径与借阅记录一致
        borrowRecordMapper.markOverdue();

        List<Book> books = this.list();
        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));
        List<BorrowRecord> records = borrowRecordMapper.selectList(null);

        int totalStock = books.stream().mapToInt(b -> b.getTotalStock() == null ? 0 : b.getTotalStock()).sum();
        int availableStock = books.stream().mapToInt(b -> b.getAvailableStock() == null ? 0 : b.getAvailableStock()).sum();

        BookStatisticsVO stats = new BookStatisticsVO();
        stats.setBookTypeCount((long) books.size());
        stats.setTotalStock(totalStock);
        stats.setAvailableStock(availableStock);
        stats.setBorrowedStock(Math.max(0, totalStock - availableStock));
        stats.setCategoryCount((long) categories.size());
        stats.setBorrowTotal((long) records.size());
        stats.setBorrowingCount(records.stream()
                .filter(r -> BorrowStatusEnum.BORROWING.getCode().equals(r.getStatus())).count());
        stats.setReturnedCount(records.stream()
                .filter(r -> BorrowStatusEnum.RETURNED.getCode().equals(r.getStatus())).count());
        stats.setOverdueCount(records.stream()
                .filter(r -> BorrowStatusEnum.BORROWING.getCode().equals(r.getStatus())
                        && Integer.valueOf(1).equals(r.getOverdue()))
                .count());

        // 分类维度统计（按分类维度，未分类图书不计入分类行）
        Map<Long, List<Book>> booksByCategory = books.stream()
                .filter(b -> b.getCategoryId() != null)
                .collect(Collectors.groupingBy(Book::getCategoryId));
        List<BookStatisticsVO.CategoryStatVO> categoryStats = new ArrayList<>();
        for (Category category : categories) {
            List<Book> categoryBooks = booksByCategory.getOrDefault(category.getId(), Collections.emptyList());
            BookStatisticsVO.CategoryStatVO stat = new BookStatisticsVO.CategoryStatVO();
            stat.setCategoryId(category.getId());
            stat.setCategoryName(category.getName());
            stat.setBookCount((long) categoryBooks.size());
            stat.setTotalStock(categoryBooks.stream().mapToInt(b -> b.getTotalStock() == null ? 0 : b.getTotalStock()).sum());
            stat.setAvailableStock(categoryBooks.stream().mapToInt(b -> b.getAvailableStock() == null ? 0 : b.getAvailableStock()).sum());
            categoryStats.add(stat);
        }
        stats.setCategoryStats(categoryStats);

        // 借阅热度 Top5
        Map<Long, List<BorrowRecord>> recordsByBook = records.stream()
                .filter(r -> r.getBookId() != null)
                .collect(Collectors.groupingBy(BorrowRecord::getBookId));
        List<BookStatisticsVO.HotBookVO> hotBooks = recordsByBook.entrySet().stream()
                .map(entry -> {
                    BorrowRecord sample = entry.getValue().get(0);
                    BookStatisticsVO.HotBookVO vo = new BookStatisticsVO.HotBookVO();
                    vo.setBookId(entry.getKey());
                    vo.setBookNo(sample.getBookNo());
                    vo.setTitle(sample.getBookTitle());
                    vo.setBorrowCount((long) entry.getValue().size());
                    vo.setBorrowingCount(entry.getValue().stream()
                            .filter(r -> BorrowStatusEnum.BORROWING.getCode().equals(r.getStatus())).count());
                    return vo;
                })
                .sorted(Comparator.comparing(BookStatisticsVO.HotBookVO::getBorrowCount)
                        .reversed().thenComparing(BookStatisticsVO.HotBookVO::getBookId))
                .limit(5)
                .collect(Collectors.toList());
        stats.setHotBooks(hotBooks);
        return stats;
    }

    @Override
    public BookStatisticsVO statistics() {
        return buildStatistics();
    }

    @Override
    public String buildAssistantSummary() {
        BookStatisticsVO stats = buildStatistics();
        LocalDateTime now = LocalDateTime.now();
        StringBuilder sb = new StringBuilder();
        sb.append("统计时间：").append(now.format(SUMMARY_TIME_FORMAT)).append("。");
        sb.append("图书共 ").append(stats.getBookTypeCount()).append(" 种，总库存 ").append(stats.getTotalStock())
                .append(" 册，可借 ").append(stats.getAvailableStock()).append(" 册，已借出 ")
                .append(stats.getBorrowedStock()).append(" 册；分类 ").append(stats.getCategoryCount()).append(" 个");
        if (!stats.getCategoryStats().isEmpty()) {
            sb.append("（").append(stats.getCategoryStats().stream().limit(10)
                    .map(c -> c.getCategoryName() + " " + c.getBookCount() + "种/可借" + c.getAvailableStock() + "册")
                    .collect(Collectors.joining("、"))).append("）");
        }
        sb.append("。借阅记录共 ").append(stats.getBorrowTotal()).append(" 条：借阅中 ")
                .append(stats.getBorrowingCount()).append(" 条，已归还 ").append(stats.getReturnedCount())
                .append(" 条，逾期未还 ").append(stats.getOverdueCount()).append(" 条。");

        if (stats.getOverdueCount() != null && stats.getOverdueCount() > 0) {
            List<BorrowRecord> overdueList = borrowRecordMapper.selectList(new LambdaQueryWrapper<BorrowRecord>()
                    .eq(BorrowRecord::getStatus, BorrowStatusEnum.BORROWING.getCode())
                    .eq(BorrowRecord::getOverdue, 1)
                    .orderByAsc(BorrowRecord::getDueTime)
                    .last("LIMIT 5"));
            if (!overdueList.isEmpty()) {
                sb.append("逾期未还明细（最多5条）：").append(overdueList.stream().map(r -> {
                    long days = r.getDueTime() == null ? 0 : Math.max(1, ChronoUnit.DAYS.between(r.getDueTime(), now));
                    return "《" + r.getBookTitle() + "》借阅人 " + r.getUsername() + "，应还 "
                            + (r.getDueTime() == null ? "-" : r.getDueTime().toLocalDate()) + "，已逾期 " + days + " 天";
                }).collect(Collectors.joining("；"))).append("。");
            }
        }
        if (!stats.getHotBooks().isEmpty()) {
            sb.append("借阅热度Top5：").append(stats.getHotBooks().stream()
                    .map(h -> "《" + h.getTitle() + "》" + h.getBorrowCount() + "次")
                    .collect(Collectors.joining("、"))).append("。");
        }
        String summary = sb.toString();
        return summary.length() > MAX_SUMMARY_LENGTH ? summary.substring(0, MAX_SUMMARY_LENGTH) + "…" : summary;
    }

    @Override
    public void deductStock(Long bookId) {
        int rows = this.baseMapper.deductStock(bookId);
        if (rows <= 0) {
            throw new CustomException("库存不足，无法借阅");
        }
    }

    @Override
    public void restoreStock(Long bookId) {
        if (bookId == null) {
            return;
        }
        this.baseMapper.restoreStock(bookId);
    }

    /**
     * 填充分类名称
     */
    private void fillCategoryName(List<Book> books) {
        if (books == null || books.isEmpty()) {
            return;
        }
        Set<Long> categoryIds = books.stream().map(Book::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> nameMap = categoryIds.isEmpty()
                ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(categoryIds).stream()
                        .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));
        books.forEach(book -> book.setCategoryName(
                book.getCategoryId() == null ? "未分类" : nameMap.getOrDefault(book.getCategoryId(), "未分类")));
    }

    /**
     * 按图书编号查询（未删除的图书）
     */
    private Book findByBookNo(String bookNo) {
        return this.getOne(new LambdaQueryWrapper<Book>().eq(Book::getBookNo, bookNo), false);
    }

    /**
     * 校验分类存在
     */
    private void checkCategory(Long categoryId) {
        if (categoryId == null || categoryMapper.selectById(categoryId) == null) {
            throw new CustomException("所选分类不存在或已被删除");
        }
    }

    /**
     * 导入行校验并填充 Book，返回错误信息（null 表示通过）
     */
    private String buildImportBook(BookImportDTO row, Map<String, Long> categoryMap,
                                   Set<String> existingNos, Set<String> fileNos, Book target) {
        String bookNo = trimToEmpty(row.getBookNo());
        if (bookNo.isEmpty()) {
            return "图书编号不能为空";
        }
        if (bookNo.length() > 32) {
            return "图书编号长度不能超过32位";
        }
        String title = trimToEmpty(row.getTitle());
        if (title.isEmpty()) {
            return "书名不能为空";
        }
        if (title.length() > 128) {
            return "书名长度不能超过128位";
        }
        String author = trimToEmpty(row.getAuthor());
        if (author.length() > 64) {
            return "作者长度不能超过64位";
        }
        String publisher = trimToEmpty(row.getPublisher());
        if (publisher.length() > 128) {
            return "出版社长度不能超过128位";
        }
        String isbn = trimToEmpty(row.getIsbn());
        if (isbn.length() > 32) {
            return "ISBN长度不能超过32位";
        }
        String description = trimToEmpty(row.getDescription());
        if (description.length() > 1000) {
            return "简介长度不能超过1000位";
        }
        String categoryName = trimToEmpty(row.getCategoryName());
        if (categoryName.isEmpty()) {
            return "分类不能为空";
        }
        Long categoryId = categoryMap.get(categoryName);
        if (categoryId == null) {
            return "分类「" + categoryName + "」不存在";
        }
        String stockText = trimToEmpty(row.getTotalStock());
        if (stockText.isEmpty()) {
            return "总库存不能为空";
        }
        int totalStock;
        try {
            totalStock = new BigDecimal(stockText).intValueExact();
        } catch (RuntimeException e) {
            return "总库存必须为整数";
        }
        if (totalStock < 0) {
            return "总库存不能小于0";
        }
        if (totalStock > 99999) {
            return "总库存不能超过99999";
        }
        if (existingNos.contains(bookNo)) {
            return "图书编号「" + bookNo + "」已存在";
        }
        if (fileNos.contains(bookNo)) {
            return "文件内图书编号「" + bookNo + "」重复";
        }
        fileNos.add(bookNo);

        target.setBookNo(bookNo);
        target.setTitle(title);
        target.setAuthor(author);
        target.setPublisher(publisher);
        target.setIsbn(isbn);
        target.setCategoryId(categoryId);
        target.setTotalStock(totalStock);
        target.setAvailableStock(totalStock);
        target.setCover("");
        target.setDescription(description);
        return null;
    }

    /**
     * 判断是否为空行（整行无任何有效内容时跳过）
     */
    private boolean isBlankRow(BookImportDTO row) {
        return StrUtil.isBlank(row.getBookNo()) && StrUtil.isBlank(row.getTitle())
                && StrUtil.isBlank(row.getAuthor()) && StrUtil.isBlank(row.getPublisher())
                && StrUtil.isBlank(row.getIsbn()) && StrUtil.isBlank(row.getCategoryName())
                && StrUtil.isBlank(row.getTotalStock()) && StrUtil.isBlank(row.getDescription());
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * 导入待保存项：记录 Excel 行号便于错误定位
     */
    private static class ImportItem {
        private final int rowNum;
        private final Book book;

        private ImportItem(int rowNum, Book book) {
            this.rowNum = rowNum;
            this.book = book;
        }
    }
}
