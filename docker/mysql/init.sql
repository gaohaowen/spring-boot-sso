-- ==========================================
-- SSO 单点登录系统 MySQL 初始化脚本
-- ==========================================

-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- ==========================================
-- 创建数据库
-- ==========================================

-- 认证服务数据库
CREATE DATABASE IF NOT EXISTS `sso_auth` 
    DEFAULT CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 用户服务数据库
CREATE DATABASE IF NOT EXISTS `sso_user` 
    DEFAULT CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 图书服务数据库
CREATE DATABASE IF NOT EXISTS `sso_book` 
    DEFAULT CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- ==========================================
-- 认证服务数据库表结构 (sso_auth)
-- ==========================================

USE `sso_auth`;

-- OAuth2 客户端表
CREATE TABLE IF NOT EXISTS `oauth_client_details` (
    `client_id` VARCHAR(256) NOT NULL COMMENT '客户端ID',
    `resource_ids` VARCHAR(256) DEFAULT NULL COMMENT '资源ID列表',
    `client_secret` VARCHAR(256) DEFAULT NULL COMMENT '客户端密钥',
    `scope` VARCHAR(256) DEFAULT NULL COMMENT '授权范围',
    `authorized_grant_types` VARCHAR(256) DEFAULT NULL COMMENT '授权类型',
    `web_server_redirect_uri` VARCHAR(256) DEFAULT NULL COMMENT '回调地址',
    `authorities` VARCHAR(256) DEFAULT NULL COMMENT '权限',
    `access_token_validity` INT DEFAULT 43200 COMMENT '访问令牌有效期(秒)',
    `refresh_token_validity` INT DEFAULT 2592000 COMMENT '刷新令牌有效期(秒)',
    `additional_information` VARCHAR(4096) DEFAULT NULL COMMENT '附加信息',
    `autoapprove` VARCHAR(256) DEFAULT NULL COMMENT '自动授权',
    PRIMARY KEY (`client_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2客户端表';

-- OAuth2 客户端令牌表
CREATE TABLE IF NOT EXISTS `oauth_client_token` (
    `token_id` VARCHAR(256) DEFAULT NULL COMMENT '令牌ID',
    `token` BLOB DEFAULT NULL COMMENT '令牌',
    `authentication_id` VARCHAR(256) NOT NULL COMMENT '认证ID',
    `user_name` VARCHAR(256) DEFAULT NULL COMMENT '用户名',
    `client_id` VARCHAR(256) DEFAULT NULL COMMENT '客户端ID',
    PRIMARY KEY (`authentication_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2客户端令牌表';

-- OAuth2 访问令牌表
CREATE TABLE IF NOT EXISTS `oauth_access_token` (
    `token_id` VARCHAR(256) DEFAULT NULL COMMENT '令牌ID',
    `token` BLOB DEFAULT NULL COMMENT '令牌',
    `authentication_id` VARCHAR(256) NOT NULL COMMENT '认证ID',
    `user_name` VARCHAR(256) DEFAULT NULL COMMENT '用户名',
    `client_id` VARCHAR(256) DEFAULT NULL COMMENT '客户端ID',
    `authentication` BLOB DEFAULT NULL COMMENT '认证信息',
    `refresh_token` VARCHAR(256) DEFAULT NULL COMMENT '刷新令牌',
    PRIMARY KEY (`authentication_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2访问令牌表';

-- OAuth2 刷新令牌表
CREATE TABLE IF NOT EXISTS `oauth_refresh_token` (
    `token_id` VARCHAR(256) DEFAULT NULL COMMENT '令牌ID',
    `token` BLOB DEFAULT NULL COMMENT '令牌',
    `authentication` BLOB DEFAULT NULL COMMENT '认证信息',
    PRIMARY KEY (`token_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2刷新令牌表';

-- OAuth2 授权码表
CREATE TABLE IF NOT EXISTS `oauth_code` (
    `code` VARCHAR(256) DEFAULT NULL COMMENT '授权码',
    `authentication` BLOB DEFAULT NULL COMMENT '认证信息'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2授权码表';

-- ==========================================
-- 用户服务数据库表结构 (sso_user)
-- ==========================================

USE `sso_user`;

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `avatar` VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_email` (`email`),
    KEY `idx_phone` (`phone`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
    `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_code` (`role_code`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '权限ID',
    `permission_name` VARCHAR(50) NOT NULL COMMENT '权限名称',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `resource_type` TINYINT DEFAULT 1 COMMENT '资源类型：1-菜单，2-按钮，3-接口',
    `resource_url` VARCHAR(255) DEFAULT NULL COMMENT '资源URL',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '权限描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_permission_code` (`permission_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_role` (`user_id`, `role_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `permission_id` BIGINT NOT NULL COMMENT '权限ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_permission` (`role_id`, `permission_id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ==========================================
-- 图书服务数据库表结构 (sso_book)
-- ==========================================

USE `sso_book`;

-- 图书分类表
CREATE TABLE IF NOT EXISTS `book_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `category_code` VARCHAR(50) NOT NULL COMMENT '分类编码',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父级ID',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '分类描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_code` (`category_code`),
    KEY `idx_parent_id` (`parent_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- 图书表
CREATE TABLE IF NOT EXISTS `book` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '图书ID',
    `isbn` VARCHAR(20) NOT NULL COMMENT 'ISBN编号',
    `title` VARCHAR(200) NOT NULL COMMENT '书名',
    `author` VARCHAR(100) DEFAULT NULL COMMENT '作者',
    `publisher` VARCHAR(100) DEFAULT NULL COMMENT '出版社',
    `publish_date` DATE DEFAULT NULL COMMENT '出版日期',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `price` DECIMAL(10, 2) DEFAULT NULL COMMENT '价格',
    `stock` INT DEFAULT 0 COMMENT '库存数量',
    `available_stock` INT DEFAULT 0 COMMENT '可借数量',
    `location` VARCHAR(50) DEFAULT NULL COMMENT '存放位置',
    `cover_image` VARCHAR(255) DEFAULT NULL COMMENT '封面图片',
    `description` TEXT DEFAULT NULL COMMENT '图书简介',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_isbn` (`isbn`),
    KEY `idx_title` (`title`),
    KEY `idx_author` (`author`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS `book_borrow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '借阅ID',
    `borrow_no` VARCHAR(50) NOT NULL COMMENT '借阅单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `borrow_date` DATETIME NOT NULL COMMENT '借阅日期',
    `due_date` DATETIME NOT NULL COMMENT '应还日期',
    `return_date` DATETIME DEFAULT NULL COMMENT '实际归还日期',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-借阅中，1-已归还，2-已逾期',
    `renew_count` INT DEFAULT 0 COMMENT '续借次数',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_borrow_no` (`borrow_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_status` (`status`),
    KEY `idx_borrow_date` (`borrow_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- 图书评论表
CREATE TABLE IF NOT EXISTS `book_comment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
    `book_id` BIGINT NOT NULL COMMENT '图书ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `content` TEXT NOT NULL COMMENT '评论内容',
    `rating` TINYINT DEFAULT 5 COMMENT '评分：1-5分',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-隐藏，1-显示',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_book_id` (`book_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书评论表';

-- ==========================================
-- 初始化测试数据
-- ==========================================

-- 初始化 OAuth2 客户端数据
USE `sso_auth`;
INSERT INTO `oauth_client_details` (`client_id`, `client_secret`, `scope`, `authorized_grant_types`, `web_server_redirect_uri`, `access_token_validity`, `refresh_token_validity`, `autoapprove`) VALUES
('user-client', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'read,write', 'authorization_code,password,refresh_token,client_credentials', 'http://localhost:3000/callback', 43200, 2592000, 'true'),
('book-client', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'read,write', 'authorization_code,password,refresh_token,client_credentials', 'http://localhost:3001/callback', 43200, 2592000, 'true');

-- 初始化用户数据
USE `sso_user`;
-- 密码为 123456 的 BCrypt 加密值
INSERT INTO `sys_user` (`username`, `password`, `email`, `phone`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKlj0a0W', 'admin@example.com', '13800138000', 1),
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKlj0a0W', 'user1@example.com', '13800138001', 1),
('user2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKlj0a0W', 'user2@example.com', '13800138002', 1);

-- 初始化角色数据
INSERT INTO `sys_role` (`role_name`, `role_code`, `description`, `status`) VALUES
('超级管理员', 'ROLE_ADMIN', '系统超级管理员，拥有所有权限', 1),
('图书管理员', 'ROLE_LIBRARIAN', '图书管理员，管理图书和借阅', 1),
('普通用户', 'ROLE_USER', '普通用户，可借阅图书', 1);

-- 初始化权限数据
INSERT INTO `sys_permission` (`permission_name`, `permission_code`, `resource_type`, `resource_url`, `parent_id`, `description`, `status`) VALUES
('用户管理', 'user:manage', 1, '/api/user/manage', 0, '用户管理菜单', 1),
('用户列表', 'user:list', 2, '/api/user/list', 1, '查看用户列表', 1),
('用户创建', 'user:create', 2, '/api/user/create', 1, '创建用户', 1),
('用户编辑', 'user:edit', 2, '/api/user/edit', 1, '编辑用户', 1),
('用户删除', 'user:delete', 2, '/api/user/delete', 1, '删除用户', 1),
('角色管理', 'role:manage', 1, '/api/role/manage', 0, '角色管理菜单', 1),
('角色列表', 'role:list', 2, '/api/role/list', 6, '查看角色列表', 1),
('图书管理', 'book:manage', 1, '/api/book/manage', 0, '图书管理菜单', 1),
('图书列表', 'book:list', 2, '/api/book/list', 8, '查看图书列表', 1),
('图书创建', 'book:create', 2, '/api/book/create', 8, '创建图书', 1),
('图书编辑', 'book:edit', 2, '/api/book/edit', 8, '编辑图书', 1),
('图书删除', 'book:delete', 2, '/api/book/delete', 8, '删除图书', 1),
('借阅管理', 'borrow:manage', 1, '/api/borrow/manage', 0, '借阅管理菜单', 1),
('借阅列表', 'borrow:list', 2, '/api/borrow/list', 13, '查看借阅列表', 1),
('借阅图书', 'borrow:book', 2, '/api/borrow/book', 13, '借阅图书', 1),
('归还图书', 'return:book', 2, '/api/borrow/return', 13, '归还图书', 1);

-- 初始化用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),  -- admin 用户关联超级管理员角色
(2, 2),  -- user1 用户关联图书管理员角色
(3, 3);  -- user2 用户关联普通用户角色

-- 初始化角色权限关联（超级管理员拥有所有权限）
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7), (1, 8), (1, 9), (1, 10), (1, 11), (1, 12), (1, 13), (1, 14), (1, 15), (1, 16),
(2, 8), (2, 9), (2, 10), (2, 11), (2, 12), (2, 13), (2, 14), (2, 15), (2, 16),  -- 图书管理员权限
(3, 9), (3, 14), (3, 15), (3, 16);  -- 普通用户权限

-- 初始化图书分类数据
USE `sso_book`;
INSERT INTO `book_category` (`category_name`, `category_code`, `parent_id`, `sort_order`, `description`, `status`) VALUES
('文学', 'LITERATURE', 0, 1, '文学类图书', 1),
('科技', 'TECHNOLOGY', 0, 2, '科技类图书', 1),
('历史', 'HISTORY', 0, 3, '历史类图书', 1),
('艺术', 'ART', 0, 4, '艺术类图书', 1),
('小说', 'NOVEL', 1, 1, '小说类图书', 1),
('诗歌', 'POETRY', 1, 2, '诗歌类图书', 1),
('计算机', 'COMPUTER', 2, 1, '计算机类图书', 1),
('自然科学', 'SCIENCE', 2, 2, '自然科学类图书', 1);

-- 初始化图书数据
INSERT INTO `book` (`isbn`, `title`, `author`, `publisher`, `publish_date`, `category_id`, `price`, `stock`, `available_stock`, `location`, `description`, `status`) VALUES
('9787020002207', '红楼梦', '曹雪芹', '人民文学出版社', '2008-07-01', 5, 59.70, 10, 8, 'A区-1排-3层', '中国古典四大名著之一', 1),
('9787544291170', '百年孤独', '加西亚·马尔克斯', '南海出版公司', '2017-08-01', 5, 55.00, 8, 6, 'A区-1排-4层', '魔幻现实主义文学代表作', 1),
('9787115428028', 'JavaScript高级程序设计', 'Nicholas C. Zakas', '人民邮电出版社', '2016-06-01', 7, 99.00, 15, 12, 'B区-2排-1层', '前端开发经典书籍', 1),
('9787111641247', '深入理解计算机系统', 'Randal E. Bryant', '机械工业出版社', '2019-12-01', 7, 139.00, 10, 9, 'B区-2排-2层', '计算机科学经典著作', 1),
('9787101003048', '史记', '司马迁', '中华书局', '2014-08-01', 3, 168.00, 5, 4, 'C区-1排-1层', '中国第一部纪传体通史', 1),
('9787532754687', '追风筝的人', '卡勒德·胡赛尼', '上海译文出版社', '2013-06-01', 5, 29.00, 12, 10, 'A区-2排-1层', '关于友谊与救赎的故事', 1),
('9787115385772', 'Python编程：从入门到实践', 'Eric Matthes', '人民邮电出版社', '2016-07-01', 7, 89.00, 20, 18, 'B区-2排-3层', 'Python入门经典教程', 1),
('9787508666456', '人类简史', '尤瓦尔·赫拉利', '中信出版社', '2017-02-01', 3, 68.00, 10, 7, 'C区-1排-2层', '从动物到上帝的人类历史', 1);

-- 初始化借阅记录数据
INSERT INTO `book_borrow` (`borrow_no`, `user_id`, `book_id`, `borrow_date`, `due_date`, `return_date`, `status`, `renew_count`) VALUES
('BR2024010001', 3, 1, '2024-01-15 10:00:00', '2024-02-15 10:00:00', NULL, 0, 0),
('BR2024010002', 3, 3, '2024-01-16 14:30:00', '2024-02-16 14:30:00', '2024-02-10 09:00:00', 1, 0),
('BR2024010003', 2, 2, '2024-01-17 09:15:00', '2024-02-17 09:15:00', NULL, 0, 1);

-- ==========================================
-- 创建索引优化查询性能
-- ==========================================

-- 用户表索引（已在建表时创建）

-- 借阅表额外索引
USE `sso_book`;
CREATE INDEX `idx_due_date` ON `book_borrow` (`due_date`);
CREATE INDEX `idx_return_date` ON `book_borrow` (`return_date`);

-- ==========================================
-- 完成
-- ==========================================
SELECT '数据库初始化完成！' AS message;