-- =========================================================
-- NCT127 智慧助手：账号、会话、消息表（应用启动时自动创建）
-- 所有语句幂等，可重复执行
-- =========================================================

CREATE TABLE IF NOT EXISTS ai_account (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    account VARCHAR(64) NOT NULL COMMENT '账号标识',
    display_name VARCHAR(64) NOT NULL COMMENT '账号展示名称',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_ai_account_account (account)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '智慧助手账号表';

CREATE TABLE IF NOT EXISTS ai_session (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '会话主键',
    account VARCHAR(64) NOT NULL COMMENT '所属账号',
    title VARCHAR(100) NOT NULL DEFAULT '新对话' COMMENT '会话标题',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_ai_session_account (account, updated_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '智慧助手会话表';

CREATE TABLE IF NOT EXISTS ai_message (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息主键',
    session_id BIGINT NOT NULL COMMENT '所属会话',
    account VARCHAR(64) NOT NULL COMMENT '所属账号（冗余，便于隔离校验）',
    role VARCHAR(16) NOT NULL COMMENT '角色：user / assistant',
    content LONGTEXT NOT NULL COMMENT '消息内容',
    status VARCHAR(16) NOT NULL DEFAULT 'done' COMMENT '状态：done / stopped',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_ai_message_session (session_id, id),
    KEY idx_ai_message_account (account)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '智慧助手消息表';

-- =========================================================
-- 图书资源管理：分类、图书、借阅流水（所有语句幂等）
-- =========================================================

CREATE TABLE IF NOT EXISTS category (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    name VARCHAR(64) NOT NULL COMMENT '分类名称',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序值（升序）',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_category_name (name),
    KEY idx_category_sort (sort)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '图书分类表';

CREATE TABLE IF NOT EXISTS book (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    book_no VARCHAR(32) NOT NULL COMMENT '图书编号（唯一）',
    title VARCHAR(128) NOT NULL COMMENT '书名',
    author VARCHAR(64) NOT NULL DEFAULT '' COMMENT '作者',
    publisher VARCHAR(128) NOT NULL DEFAULT '' COMMENT '出版社',
    isbn VARCHAR(32) NOT NULL DEFAULT '' COMMENT 'ISBN',
    category_id BIGINT NULL COMMENT '分类ID（category.id）',
    total_stock INT NOT NULL DEFAULT 0 COMMENT '总库存',
    available_stock INT NOT NULL DEFAULT 0 COMMENT '可借库存',
    cover VARCHAR(255) NOT NULL DEFAULT '' COMMENT '封面地址',
    description VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '简介',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_book_book_no (book_no),
    KEY idx_book_category (category_id),
    KEY idx_book_title (title),
    KEY idx_book_deleted (deleted)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '图书表';

CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    book_id BIGINT NOT NULL COMMENT '图书ID（book.id）',
    book_no VARCHAR(32) NOT NULL COMMENT '图书编号（冗余，便于展示）',
    book_title VARCHAR(128) NOT NULL COMMENT '书名（冗余，便于展示）',
    user_id BIGINT NOT NULL COMMENT '借阅人ID（user.id）',
    username VARCHAR(64) NOT NULL COMMENT '借阅人账号（冗余，便于展示）',
    borrow_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
    due_time DATETIME NOT NULL COMMENT '应还时间',
    return_time DATETIME NULL DEFAULT NULL COMMENT '归还时间',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1-借阅中 2-已归还',
    overdue TINYINT NOT NULL DEFAULT 0 COMMENT '是否逾期：0-否 1-是',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_borrow_book (book_id),
    KEY idx_borrow_user (user_id),
    KEY idx_borrow_status_due (status, due_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '借阅记录表';
