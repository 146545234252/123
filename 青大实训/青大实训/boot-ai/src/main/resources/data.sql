-- 初始化默认智慧助手账号（幂等，重复启动不会产生重复数据）
INSERT IGNORE INTO ai_account (account, display_name) VALUES ('operator', '客户运营');
INSERT IGNORE INTO ai_account (account, display_name) VALUES ('service', '客服坐席');
INSERT IGNORE INTO ai_account (account, display_name) VALUES ('admin', '运营管理员');

-- 初始化基础图书分类（幂等，固定主键避免重复写入）
INSERT IGNORE INTO category (id, name, sort) VALUES (1, '文学', 1);
INSERT IGNORE INTO category (id, name, sort) VALUES (2, '计算机', 2);
INSERT IGNORE INTO category (id, name, sort) VALUES (3, '历史', 3);
INSERT IGNORE INTO category (id, name, sort) VALUES (4, '艺术', 4);
INSERT IGNORE INTO category (id, name, sort) VALUES (5, '科学', 5);
INSERT IGNORE INTO category (id, name, sort) VALUES (6, '经济管理', 6);

-- 初始化示例图书（幂等，以 book_no 唯一键防重）
INSERT IGNORE INTO book (id, book_no, title, author, publisher, isbn, category_id, total_stock, available_stock, description) VALUES
(1, 'BK-0001', '活着', '余华', '作家出版社', '9787506365437', 1, 5, 5, '讲述一个人一生的苦难与坚韧。'),
(2, 'BK-0002', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '9787544253994', 1, 4, 4, '魔幻现实主义文学代表作。'),
(3, 'BK-0003', '深入理解Java虚拟机', '周志明', '机械工业出版社', '9787111641247', 2, 6, 6, 'JVM 高级特性与最佳实践。'),
(4, 'BK-0004', '算法导论', 'Thomas H. Cormen', '机械工业出版社', '9787111407010', 2, 3, 3, '计算机算法经典教材。'),
(5, 'BK-0005', '万历十五年', '黄仁宇', '生活·读书·新知三联书店', '9787108009821', 3, 4, 4, '从1587年切入的明代历史观察。'),
(6, 'BK-0006', '艺术的故事', '贡布里希', '广西美术出版社', '9787549416639', 4, 2, 2, '西方艺术史入门经典。'),
(7, 'BK-0007', '时间简史', '史蒂芬·霍金', '湖南科学技术出版社', '9787535732309', 5, 3, 3, '宇宙学科的经典科普读物。'),
(8, 'BK-0008', '经济学原理', '曼昆', '北京大学出版社', '9787301256916', 6, 5, 5, '经济学入门教材。');
