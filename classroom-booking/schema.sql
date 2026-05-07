-- ============================================================
-- 教室预约系统 - 建表语句
-- 数据库: MySQL 8.0
-- ============================================================

CREATE DATABASE IF NOT EXISTS classroom_booking
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE classroom_booking;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    real_name   VARCHAR(50),
    role        VARCHAR(20)  NOT NULL DEFAULT 'TEACHER',  -- TEACHER / ADMIN
    phone       VARCHAR(20),
    department  VARCHAR(100),
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 教室表
CREATE TABLE IF NOT EXISTS t_room (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    building    VARCHAR(100),
    floor       INT,
    capacity    INT          NOT NULL DEFAULT 0,
    equipment   VARCHAR(500),          -- 设备描述: 投影仪,空调等
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE', -- AVAILABLE / MAINTENANCE / DISABLED
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 预约表
CREATE TABLE IF NOT EXISTS t_booking (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT       NOT NULL,          -- 预约人
    room_id         BIGINT       NOT NULL,          -- 教室
    title           VARCHAR(200),                    -- 预约主题
    booking_date    DATE         NOT NULL,           -- 预约日期
    start_time      TIME         NOT NULL,           -- 开始时间
    end_time        TIME         NOT NULL,           -- 结束时间
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
        -- PENDING / APPROVED / REJECTED / CANCELLED / CHECKED_IN / COMPLETED
    checkin_photo   VARCHAR(500),                    -- 打卡照片路径
    checkin_time    DATETIME,
    checkout_time   DATETIME,
    device_feedback VARCHAR(1000),                   -- 设备反馈 JSON
    approver_id     BIGINT,                          -- 审批人
    approve_remark  VARCHAR(500),
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_room_date (room_id, booking_date),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 课表导入表
CREATE TABLE IF NOT EXISTS t_schedule (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    teacher_name VARCHAR(50),
    course_name  VARCHAR(200) NOT NULL,
    room_name    VARCHAR(100),
    day_of_week  INT          NOT NULL,          -- 1=周一 .. 7=周日
    start_time   TIME         NOT NULL,
    end_time     TIME         NOT NULL,
    semester     VARCHAR(50),                     -- 学期标识
    raw_data     VARCHAR(500),                    -- 原始导入行
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_teacher (teacher_name),
    INDEX idx_room_day (room_name, day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- 管理员账号由 Spring Boot DataInitializer 自动创建
-- 默认账号: admin / admin123
-- ============================================================
