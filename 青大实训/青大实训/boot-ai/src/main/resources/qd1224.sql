/*
 Navicat Premium Dump SQL

 Source Server         : 连接1
 Source Server Type    : MySQL
 Source Server Version : 80044 (8.0.44)
 Source Host           : localhost:3306
 Source Schema         : qd1224

 Target Server Type    : MySQL
 Target Server Version : 80044 (8.0.44)
 File Encoding         : 65001

 Date: 26/12/2026 15:27:25
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ai_account
-- ----------------------------
DROP TABLE IF EXISTS `ai_account`;
CREATE TABLE `ai_account`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号标识',
  `display_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '账号展示名称',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_ai_account_account`(`account` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 69 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '智慧助手账号表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_account
-- ----------------------------
INSERT INTO `ai_account` VALUES (1, 'operator', '客户运营', '2026-12-26 10:29:15');
INSERT INTO `ai_account` VALUES (2, 'service', '客服坐席', '2026-12-26 10:29:15');
INSERT INTO `ai_account` VALUES (3, 'admin', '运营管理员', '2026-12-26 10:29:15');
INSERT INTO `ai_account` VALUES (7, 'admit', 'admit', '2026-12-26 10:59:06');
INSERT INTO `ai_account` VALUES (50, '张三', '张三', '2026-12-26 12:05:20');

-- ----------------------------
-- Table structure for ai_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息主键',
  `session_id` bigint NOT NULL COMMENT '所属会话',
  `account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '所属账号（冗余，便于隔离校验）',
  `role` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色：user / assistant',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `status` varchar(16) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'done' COMMENT '状态：done / stopped',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_ai_message_session`(`session_id` ASC, `id` ASC) USING BTREE,
  INDEX `idx_ai_message_account`(`account` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '智慧助手消息表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_message
-- ----------------------------
INSERT INTO `ai_message` VALUES (2, 2, 'admin', 'user', '为新客户设计一套首访回访话术', 'done', '2026-12-26 11:04:18');
INSERT INTO `ai_message` VALUES (3, 2, 'admin', 'assistant', '1. 开场问候\n   - \"您好，我是[公司名称]的[您的姓名]，非常感谢您对我们产品的关注。\"\n\n2. 确认信息\n   - \"请问您是[客户姓名]吗？今天我们想对您的首次体验进行一些简单的回访，以便我们更好地了解您的需求。\"\n\n3. 回访目的说明\n   - \"我们希望通过这次回访，了解您对产品的初步感受，以及是否有任何疑问或需要我们协助的地方。\"\n\n4. 回访问题\n   - \"以下是我们的一些问题，请您根据自己的实际情况回答：\"\n   - a. \"您对产品的首次使用体验如何？\"\n   - b. \"您觉得产品的主要优点和需要改进的地方是什么？\"\n   - c. \"您在使用过程中是否遇到了任何困难或问题？\"\n   - d. \"您对我们的服务有什么建议或期望？\"\n\n5. 互动与反馈\n   - \"请您详细描述一下您的感受，这样我们可以更好地了解您的需求，并为您提供更优质的服务。\"\n\n6. 提供帮助\n   - \"如果您在使用过程中有任何疑问或需要帮助，请随时告诉我，我会尽力为您解答或提供解决方案。\"\n\n7. 结束语\n   - \"非常感谢您抽出宝贵时间参与我们的回访，您的反馈对我们非常重要。我们会根据您的意见进行改进，并期待与您建立长期的合作关系。\"\n\n8. 邀请后续联系\n   - \"如果您有任何其他问题或需要进一步的帮助，请随时联系我。同时，我们也将在未来为您提供更多有关产品的信息和优惠活动，敬请期待。\"\n\n9. 表达感谢\n   - \"再次感谢您的支持，祝您使用愉快！\"\n\n10. 结束\n    - \"如果您没有其他问题，那我就先为您记录一下本次回访的内容，然后我们就可以结束了。谢谢您的配合！\"', 'done', '2026-12-26 11:08:48');
INSERT INTO `ai_message` VALUES (4, 3, 'admin', 'user', '如何对客户做分层运营？', 'done', '2026-12-26 11:08:57');
INSERT INTO `ai_message` VALUES (5, 3, 'admin', 'assistant', '1. **数据收集与分析**\n   - 收集客户的基本信息、购买历史、互动记录等数据。\n   - 分析客户数据，识别关键指标，如消费金额、购买频率、产品偏好等。\n\n2. **客户细分**\n   - 根据收集到的数据，将客户分为不同的群体，如高价值客户、活跃客户、沉默客户等。\n   - 可以使用RFM（最近一次购买、频率、货币）模型或客户生命周期价值（CLV）进行细分。\n\n3. **制定分层策略**\n   - **高价值客户**：提供个性化服务、专属优惠、优先服务。\n   - **活跃客户**：维持互动，提供新产品的试用机会，增加复购率。\n   - **沉默客户**：通过营销活动唤醒兴趣，提供针对性的优惠或服务。\n\n4. **实施分层运营**\n   - **个性化沟通**：根据客户群体特点，定制不同类型的沟通内容。\n   - **营销活动**：针对不同层次客户设计差异化的营销活动。\n   - **服务优化**：提供定制化服务，满足不同客户群体的需求。\n\n5. **效果评估与优化**\n   - 跟踪分层运营的效果，包括客户满意度、转化率、ROI等指标。\n   - 根据效果反馈调整分层策略，优化运营活动。\n\n6. **分点步骤**\n   - **数据收集**：建立客户数据库，定期更新。\n   - **数据分析**：运用数据分析工具，识别客户特征和需求。\n   - **细分客户**：根据分析结果，划分客户群体。\n   - **制定策略**：为每个客户群体设计运营方案。\n   - **执行活动**：实施营销和服务活动。\n   - **评估效果**：定期评估运营效果，调整策略。', 'done', '2026-12-26 11:09:09');
INSERT INTO `ai_message` VALUES (6, 4, 'operator', 'user', '帮我梳理本周客户反馈的高频问题', 'done', '2026-12-26 11:09:16');
INSERT INTO `ai_message` VALUES (7, 4, 'operator', 'assistant', '1. **产品使用问题**\n   - 产品操作复杂，用户反馈操作指南不够详细。\n   - 某功能模块响应速度慢，影响使用体验。\n\n2. **售后服务问题**\n   - 售后响应时间过长，用户等待满意度低。\n   - 客服人员专业知识不足，无法解决用户问题。\n\n3. **功能需求**\n   - 请求增加新功能，如个性化推荐、数据分析工具等。\n   - 希望优化现有功能，提升使用便捷性。\n\n4. **账户管理**\n   - 用户反馈账户登录频繁出现错误。\n   - 询问账户安全设置如何加强。\n\n5. **价格与政策**\n   - 对价格调整表示不满，认为价格过高或存在不公平之处。\n   - 对优惠政策或折扣活动不明确，希望提供更详细的说明。\n\n6. **界面与设计**\n   - 界面设计不够友好，用户操作不便。\n   - 字体大小、颜色搭配影响阅读体验。\n\n7. **内容质量**\n   - 反馈部分内容质量不高，希望提高内容审核标准。\n   - 内容更新不及时，信息滞后。\n\n分点步骤：\n- 收集本周客户反馈数据，包括在线客服、社交媒体、用户反馈表等渠道。\n- 对收集到的反馈进行分类整理，识别高频问题。\n- 分析每个问题产生的原因，如产品设计、服务流程、市场策略等。\n- 对高频问题进行优先级排序，制定解决方案。\n- 通知相关部门或团队，制定具体行动计划。\n- 定期跟踪问题解决进度，并向客户反馈处理结果。', 'done', '2026-12-26 11:09:25');
INSERT INTO `ai_message` VALUES (8, 5, 'admit', 'user', '帮我梳理本周客户反馈的高频问题', 'done', '2026-12-26 11:35:01');
INSERT INTO `ai_message` VALUES (9, 5, 'admit', 'assistant', '1. **产品使用问题**\n   - 分点步骤：\n     - 收集本周客户服务记录，筛选出产品使用相关的反馈。\n     - 对产品使用问题进行分类，如操作流程、功能应用、性能问题等。\n     - 统计每类问题的反馈次数，找出反馈频率最高的几个问题。\n\n2. **售后服务问题**\n   - 分点步骤：\n     - 分析客户反馈，识别售后服务相关的投诉。\n     - 按服务响应速度、问题解决效率、服务态度等方面进行分类。\n     - 统计各类售后问题出现的频次，确定高频问题。\n\n3. **功能需求**\n   - 分点步骤：\n     - 整理客户提出的改进建议或新增功能需求。\n     - 按功能模块或需求类型进行分类。\n     - 统计每个功能模块或需求类型的需求次数，找出需求最集中的领域。\n\n4. **账户与权限问题**\n   - 分点步骤：\n     - 梳理客户在账户管理、权限设置方面的反馈。\n     - 分析问题类型，如登录问题、权限调整、账户冻结等。\n     - 统计各类账户与权限问题的反馈量。\n\n5. **价格与政策**\n   - 分点步骤：\n     - 搜集客户对价格、优惠政策等方面的疑问和不满。\n     - 分析价格敏感点，如价格变动、优惠条件等。\n     - 统计相关问题的反馈频率。\n\n6. **系统稳定性与安全**\n   - 分点步骤：\n     - 检查客户关于系统崩溃、数据丢失、安全漏洞等方面的反馈。\n     - 分类系统稳定性与安全问题。\n     - 统计问题出现的次数。\n\n通过以上步骤，您可以清晰地梳理出本周客户反馈的高频问题，并据此制定相应的解决方案或改进措施。', 'done', '2026-12-26 11:35:15');
INSERT INTO `ai_message` VALUES (10, 5, 'admit', 'user', '你知道NCT127吗', 'done', '2026-12-26 11:35:29');
INSERT INTO `ai_message` VALUES (11, 5, 'admit', 'assistant', '是的，我知道NCT 127。NCT 127是韩国SM娱乐公司推出的男子音乐组合NCT的子团体之一。NCT（Neo Culture Technology）是一个大型男子音乐组合项目，旨在通过无限扩展的成员和多样化的音乐风格来满足全球粉丝的多元化需求。\n\nNCT 127以其强大的舞蹈实力和音乐作品而闻名，特别以其独特的“127”概念，即在任何地点都能进行表演的能力，以及其音乐中的“K-pop”风格而受到粉丝的喜爱。这个子团体通常以127名成员的身份进行活动，但实际上每次公开活动或音乐作品中只会有少数成员参与。\n\nNCT 127的音乐风格多样，从流行、嘻哈到R&B，都有涉猎，他们的歌曲经常在各大音乐排行榜上取得优异成绩。', 'done', '2026-12-26 11:35:36');
INSERT INTO `ai_message` VALUES (12, 5, 'admit', 'user', '青岛大学', 'done', '2026-12-26 11:35:44');
INSERT INTO `ai_message` VALUES (13, 5, 'admit', 'assistant', '青岛大学（Qingdao University）是中国山东省青岛市的一所综合性大学，位于美丽的海滨城市青岛。以下是关于青岛大学的一些基本信息：\n\n1. **历史背景**：\n   - 青岛大学成立于1992年，由原青岛大学、山东海洋学院、山东纺织工学院三校合并而成。\n\n2. **学科设置**：\n   - 学校设有多个学院，涵盖文学、理学、工学、医学、经济学、管理学、法学、教育学、艺术学等多个学科门类。\n\n3. **师资力量**：\n   - 青岛大学拥有一支高素质的师资队伍，包括多位教授、副教授和博士研究生导师。\n\n4. **科研水平**：\n   - 学校注重科研工作，设有多个科研机构和实验室，承担了多项国家级和省部级科研项目。\n\n5. **国际合作**：\n   - 青岛大学与世界多个国家和地区的高校建立了合作关系，开展学术交流和师生互访。\n\n6. **校园环境**：\n   - 青岛大学校园环境优美，位于青岛市市南区，临近海边，是学习和生活的理想场所。\n\n7. **社会声誉**：\n   - 青岛大学在社会上享有较高的声誉，是山东省内重要的高等学府之一。\n\n青岛大学致力于培养高素质的专门人才，为社会的发展做出了积极贡献。', 'done', '2026-12-26 11:35:52');
INSERT INTO `ai_message` VALUES (14, 6, '张三', 'user', '如何对客户做分层运营？', 'done', '2026-12-26 13:53:45');
INSERT INTO `ai_message` VALUES (15, 6, '张三', 'assistant', '对客户进行分层运营，可以按照以下步骤进行：\n\n1. **数据收集与分析**\n   - 收集客户的基本信息（如年龄、性别、职业、居住地）。\n   - 分析客户的消费行为（如购买频率、消费金额、偏好等）。\n   - 考察客户的互动数据（如浏览量、点击率、参与度）。\n\n2. **客户分层**\n   - **按消费能力分层**：根据客户的消费金额或购买频率，分为高、中、低三个消费层级。\n   - **按购买行为分层**：根据购买产品或服务的类型，分为不同兴趣或需求的群体。\n   - **按忠诚度分层**：根据客户的历史互动和购买记录，分为高忠诚度、中忠诚度、低忠诚度。\n   - **按互动频率分层**：根据客户与品牌互动的频率，分为活跃、一般、不活跃。\n\n3. **制定分层策略**\n   - **高价值客户**：提供个性化推荐、专属优惠、优先服务。\n   - **中价值客户**：提供常规优惠、定期互动、新品介绍。\n   - **低价值客户**：提供基础服务、入门优惠、引导参与活动。\n\n4. **执行分层运营**\n   - **个性化营销**：针对不同层级客户，制定差异化的营销内容。\n   - **定制化服务**：根据客户需求和偏好，提供定制化的产品或服务。\n   - **定期跟进**：对客户进行定期回访，了解需求变化，调整运营策略。\n\n5. **效果评估与优化**\n   - **跟踪效果**：监控不同层级客户的响应率和转化率。\n   - **数据分析', 'stopped', '2026-12-26 13:53:58');

-- ----------------------------
-- Table structure for ai_session
-- ----------------------------
DROP TABLE IF EXISTS `ai_session`;
CREATE TABLE `ai_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话主键',
  `account` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '所属账号',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '新对话' COMMENT '会话标题',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_ai_session_account`(`account` ASC, `updated_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '智慧助手会话表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of ai_session
-- ----------------------------
INSERT INTO `ai_session` VALUES (2, 'admin', '为新客户设计一套首访回访话术', '2026-12-26 11:04:18', '2026-12-26 11:08:48');
INSERT INTO `ai_session` VALUES (3, 'admin', '如何对客户做分层运营？', '2026-12-26 11:08:56', '2026-12-26 11:09:09');
INSERT INTO `ai_session` VALUES (4, 'operator', '帮我梳理本周客户反馈的高频问题', '2026-12-26 11:09:16', '2026-12-26 11:09:25');
INSERT INTO `ai_session` VALUES (5, 'admit', '帮我梳理本周客户反馈的高频问题', '2026-12-26 11:35:01', '2026-12-26 11:35:52');
INSERT INTO `ai_session` VALUES (6, '张三', '如何对客户做分层运营？', '2026-12-26 13:53:45', '2026-12-26 13:53:58');

-- ----------------------------
-- Table structure for book
-- ----------------------------
DROP TABLE IF EXISTS `book`;
CREATE TABLE `book`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `book_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '图书编号（唯一）',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '书名',
  `author` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '作者',
  `publisher` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '出版社',
  `isbn` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT 'ISBN',
  `category_id` bigint NULL DEFAULT NULL COMMENT '分类ID（category.id）',
  `total_stock` int NOT NULL DEFAULT 0 COMMENT '总库存',
  `available_stock` int NOT NULL DEFAULT 0 COMMENT '可借库存',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '封面地址',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '' COMMENT '简介',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_book_book_no`(`book_no` ASC) USING BTREE,
  INDEX `idx_book_category`(`category_id` ASC) USING BTREE,
  INDEX `idx_book_title`(`title` ASC) USING BTREE,
  INDEX `idx_book_deleted`(`deleted` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '图书表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of book
-- ----------------------------
INSERT INTO `book` VALUES (1, 'BK-0001', '活着', '余华', '作家出版社', '9787506365437', 1, 5, 5, '', '讲述一个人一生的苦难与坚韧。', 0, '2026-12-26 11:31:02', '2026-12-26 11:53:18');
INSERT INTO `book` VALUES (2, 'BK-0002', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '9787544253994', 1, 4, 4, '', '魔幻现实主义文学代表作。', 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `book` VALUES (3, 'BK-0003', '深入理解Java虚拟机', '周志明', '机械工业出版社', '9787111641247', 2, 6, 6, '', 'JVM 高级特性与最佳实践。', 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `book` VALUES (4, 'BK-0004', '算法导论', 'Thomas H. Cormen', '机械工业出版社', '9787111407010', 2, 3, 3, '', '计算机算法经典教材。', 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `book` VALUES (5, 'BK-0005', '万历十五年', '黄仁宇', '生活·读书·新知三联书店', '9787108009821', 3, 4, 4, '', '从1587年切入的明代历史观察。', 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `book` VALUES (6, 'BK-0006', '艺术的故事', '贡布里希', '广西美术出版社', '9787549416639', 4, 2, 2, '', '西方艺术史入门经典。', 0, '2026-12-26 11:31:02', '2026-12-26 11:59:09');
INSERT INTO `book` VALUES (7, 'BK-0007', '时间简史', '史蒂芬·霍金', '湖南科学技术出版社', '9787535732309', 5, 3, 3, '', '宇宙学科的经典科普读物。', 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `book` VALUES (8, 'BK-0008', '经济学原理', '曼昆', '北京大学出版社', '9787301256916', 6, 5, 5, '', '经济学入门教材。', 0, '2026-12-26 11:31:02', '2026-12-26 14:38:05');

-- ----------------------------
-- Table structure for borrow_record
-- ----------------------------
DROP TABLE IF EXISTS `borrow_record`;
CREATE TABLE `borrow_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `book_id` bigint NOT NULL COMMENT '图书ID（book.id）',
  `book_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '图书编号（冗余，便于展示）',
  `book_title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '书名（冗余，便于展示）',
  `user_id` bigint NOT NULL COMMENT '借阅人ID（user.id）',
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '借阅人账号（冗余，便于展示）',
  `borrow_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '借出时间',
  `due_time` datetime NOT NULL COMMENT '应还时间',
  `return_time` datetime NULL DEFAULT NULL COMMENT '归还时间',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态：1-借阅中 2-已归还',
  `overdue` tinyint NOT NULL DEFAULT 0 COMMENT '是否逾期：0-否 1-是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_borrow_book`(`book_id` ASC) USING BTREE,
  INDEX `idx_borrow_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_borrow_status_due`(`status` ASC, `due_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '借阅记录表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of borrow_record
-- ----------------------------
INSERT INTO `borrow_record` VALUES (1, 6, 'BK-0006', '艺术的故事', 4, 'admit', '2026-12-26 11:58:58', '2027-01-25 11:58:58', '2026-12-26 11:59:09', 2, 0, '2026-12-26 11:58:57', '2026-12-26 11:59:09');
INSERT INTO `borrow_record` VALUES (2, 8, 'BK-0008', '经济学原理', 1, '张三', '2026-12-26 13:54:07', '2027-01-25 13:54:07', '2026-12-26 13:54:18', 2, 0, '2026-12-26 13:54:07', '2026-12-26 13:54:18');
INSERT INTO `borrow_record` VALUES (3, 8, 'BK-0008', '经济学原理', 4, 'admit', '2026-12-26 13:55:41', '2027-01-25 13:55:41', '2026-12-26 13:55:47', 2, 0, '2026-12-26 13:55:41', '2026-12-26 13:55:47');
INSERT INTO `borrow_record` VALUES (4, 8, 'BK-0008', '经济学原理', 4, 'admit', '2026-12-26 14:37:58', '2027-01-25 14:37:58', '2026-12-26 14:38:05', 2, 0, '2026-12-26 14:37:58', '2026-12-26 14:38:05');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序值（升序）',
  `deleted` tinyint NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category_name`(`name` ASC) USING BTREE,
  INDEX `idx_category_sort`(`sort` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '图书分类表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '文学', 1, 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `category` VALUES (2, '计算机', 2, 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `category` VALUES (3, '历史', 3, 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `category` VALUES (4, '艺术', 4, 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `category` VALUES (5, '科学', 5, 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');
INSERT INTO `category` VALUES (6, '经济管理', 6, 0, '2026-12-26 11:31:02', '2026-12-26 11:31:02');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `role` int NULL DEFAULT NULL,
  `realname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `status` tinyint NULL DEFAULT 1 COMMENT '0-禁用 1-启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, '张三', '123456', 1, '张三丰', 1);
INSERT INTO `user` VALUES (2, '李四', '123', 1, '李四光', 1);
INSERT INTO `user` VALUES (3, '王五', '123', 1, '王五六', 1);
INSERT INTO `user` VALUES (4, 'admit', 'admit', 3, '管理员', 1);
INSERT INTO `user` VALUES (5, '2023204499', '123456', 3, 'qqq', 1);
INSERT INTO `user` VALUES (6, 'qq', '123', 3, 'qqqq', 1);

SET FOREIGN_KEY_CHECKS = 1;
