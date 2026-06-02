-- ============================================
-- 考勤管理系统 — 数据库初始化脚本
-- ============================================

-- 1. 创建数据库（如已存在则跳过）
CREATE DATABASE IF NOT EXISTS attendance
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE attendance;

-- 2. 用户表（t_user）
-- Spring Security 的 UserDetails 实现
CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT          AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username    VARCHAR(50)     NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(255)    NOT NULL COMMENT '加密后的密码',
    role        VARCHAR(20)     NOT NULL DEFAULT 'USER' COMMENT '角色：USER（普通员工）/ ADMIN（管理员）',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 3. 打卡记录表（t_checkin）
CREATE TABLE IF NOT EXISTS t_checkin (
    id          BIGINT          AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id     BIGINT          NOT NULL COMMENT '用户ID',
    check_time  DATETIME        NOT NULL COMMENT '打卡时间',
    type        VARCHAR(10)     NOT NULL COMMENT '打卡类型：WORK_IN（上班）/ WORK_OUT（下班）',
    check_date  DATE            NOT NULL COMMENT '打卡日期',
    INDEX idx_user_date (user_id, check_date),
    INDEX idx_user_time (user_id, check_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='打卡记录表';

-- 4. 请假记录表（t_leave）
CREATE TABLE IF NOT EXISTS t_leave (
    id              BIGINT          AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    user_id         BIGINT          NOT NULL COMMENT '申请人ID',
    type            VARCHAR(20)     NOT NULL COMMENT '请假类型：PERSONAL（事假）/ SICK（病假）/ ANNUAL（年假）/ OTHER（其他）',
    start_time      DATE            NOT NULL COMMENT '开始日期',
    end_time        DATE            NOT NULL COMMENT '结束日期',
    reason          VARCHAR(500)    NULL COMMENT '请假理由',
    status          VARCHAR(10)     NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING（待审批）/ APPROVED（已通过）/ REJECTED（已拒绝）',
    approve_by      BIGINT          NULL COMMENT '审批人ID',
    approve_remark  VARCHAR(255)    NULL COMMENT '审批备注',
    approve_time    DATETIME        NULL COMMENT '审批时间',
    INDEX idx_user (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='请假记录表';

-- 5. 插入测试数据（可选）
-- 管理员账号：admin / admin123
-- 员工账号：employee / 123456
INSERT INTO t_user (username, password, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
('employee', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER')
ON DUPLICATE KEY UPDATE username = VALUES(username);
