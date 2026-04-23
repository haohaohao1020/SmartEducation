-- 创建数据库
CREATE DATABASE IF NOT EXISTS smart_education DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE smart_education;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(255) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `role` INT(1) NOT NULL DEFAULT 1 COMMENT '角色：1-学生，2-教师，3-管理员',
    `status` INT(1) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(18) DEFAULT NULL COMMENT '身份证号',
    `school` VARCHAR(100) DEFAULT NULL COMMENT '学校',
    `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
    `introduce` VARCHAR(1000) DEFAULT NULL COMMENT '个人简介',
    `teacher_qualification` VARCHAR(500) DEFAULT NULL COMMENT '教师资格证',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_role` (`role`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 学科分类表
CREATE TABLE IF NOT EXISTS `subject_category` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(500) DEFAULT NULL COMMENT '分类图标',
    `sort` INT(11) NOT NULL DEFAULT 0 COMMENT '排序',
    `status` INT(1) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学科分类表';

-- 课程分类表
CREATE TABLE IF NOT EXISTS `course_category` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `subject_category_id` BIGINT(20) NOT NULL COMMENT '学科分类ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(500) DEFAULT NULL COMMENT '分类图标',
    `sort` INT(11) NOT NULL DEFAULT 0 COMMENT '排序',
    `status` INT(1) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_subject_category` (`subject_category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程分类表';

-- 课程表
CREATE TABLE IF NOT EXISTS `course` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `teacher_id` BIGINT(20) NOT NULL COMMENT '教师ID',
    `course_name` VARCHAR(100) NOT NULL COMMENT '课程名称',
    `description` TEXT COMMENT '课程简介',
    `cover` VARCHAR(500) DEFAULT NULL COMMENT '课程封面',
    `video_url` VARCHAR(500) DEFAULT NULL COMMENT '课程视频地址',
    `subject_category_id` BIGINT(20) NOT NULL COMMENT '学科分类ID',
    `course_category_id` BIGINT(20) NOT NULL COMMENT '课程分类ID',
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '课程价格',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `status` INT(1) NOT NULL DEFAULT 0 COMMENT '状态：0-下架，1-上架',
    `audit_status` INT(1) NOT NULL DEFAULT 0 COMMENT '审核状态：0-待审核，1-审核通过，2-审核不通过',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `view_count` INT(11) NOT NULL DEFAULT 0 COMMENT '浏览次数',
    `enroll_count` INT(11) NOT NULL DEFAULT 0 COMMENT '选课人数',
    `favorite_count` INT(11) NOT NULL DEFAULT 0 COMMENT '收藏次数',
    `duration` INT(11) DEFAULT NULL COMMENT '课程时长（秒）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_teacher` (`teacher_id`),
    KEY `idx_subject_category` (`subject_category_id`),
    KEY `idx_course_category` (`course_category_id`),
    KEY `idx_status` (`status`),
    KEY `idx_audit_status` (`audit_status`),
    KEY `idx_course_name` (`course_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 选课记录表
CREATE TABLE IF NOT EXISTS `enrollment` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `course_id` BIGINT(20) NOT NULL COMMENT '课程ID',
    `price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '选课价格',
    `status` INT(1) NOT NULL DEFAULT 1 COMMENT '状态：0-已取消，1-已选课，2-已完成',
    `enroll_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    `complete_time` DATETIME DEFAULT NULL COMMENT '完成时间',
    `progress` INT(11) NOT NULL DEFAULT 0 COMMENT '学习进度（百分比）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    KEY `idx_student` (`student_id`),
    KEY `idx_course` (`course_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课记录表';

-- 收藏表
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `student_id` BIGINT(20) NOT NULL COMMENT '学生ID',
    `course_id` BIGINT(20) NOT NULL COMMENT '课程ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_student_course` (`student_id`, `course_id`),
    KEY `idx_student` (`student_id`),
    KEY `idx_course` (`course_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- 文件信息表
CREATE TABLE IF NOT EXISTS `file_info` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT(20) NOT NULL COMMENT '上传用户ID',
    `original_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_name` VARCHAR(255) NOT NULL COMMENT '存储文件名',
    `file_type` VARCHAR(50) DEFAULT NULL COMMENT '文件类型',
    `file_size` BIGINT(20) NOT NULL DEFAULT 0 COMMENT '文件大小（字节）',
    `file_url` VARCHAR(500) NOT NULL COMMENT '文件访问地址',
    `storage_path` VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    `status` INT(1) NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` INT(1) NOT NULL DEFAULT 0 COMMENT '删除标记：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`),
    KEY `idx_file_type` (`file_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件信息表';

-- 插入初始数据
-- 管理员账号（密码：admin123，使用BCrypt加密）
INSERT INTO `user` (`username`, `password`, `nickname`, `role`, `status`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', 3, 1);

-- 学科分类数据
INSERT INTO `subject_category` (`name`, `sort`, `status`) VALUES
('语文', 1, 1),
('数学', 2, 1),
('英语', 3, 1),
('物理', 4, 1),
('化学', 5, 1),
('生物', 6, 1),
('历史', 7, 1),
('地理', 8, 1),
('政治', 9, 1),
('计算机', 10, 1);

-- 课程分类数据
INSERT INTO `course_category` (`subject_category_id`, `name`, `sort`, `status`) VALUES
(1, '基础知识', 1, 1),
(1, '阅读理解', 2, 1),
(1, '写作技巧', 3, 1),
(2, '代数', 1, 1),
(2, '几何', 2, 1),
(2, '概率统计', 3, 1),
(3, '词汇语法', 1, 1),
(3, '听力口语', 2, 1),
(3, '阅读理解', 3, 1),
(10, 'Java开发', 1, 1),
(10, 'Python开发', 2, 1),
(10, 'Web前端', 3, 1),
(10, '数据库', 4, 1);
