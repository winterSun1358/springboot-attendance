package com.company.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 考勤管理系统 — 应用启动入口
 * <p>
 * 基于 Spring Boot 3 + Spring Security + JPA 构建，
 * 提供签到签退、请假审批、考勤统计与报表导出等 REST API。
 */
@SpringBootApplication
public class AttendanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AttendanceApplication.class, args);
    }

}
