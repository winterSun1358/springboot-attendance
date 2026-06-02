package com.company.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 员工月度考勤统计 DTO
 */
@Data
@AllArgsConstructor
public class EmployeeStatsDTO {
    private Long userId;           // 用户ID
    private String username;       // 用户名
    private int checkinDays;       // 出勤天数（同时有上下班打卡才算）
    private double totalHours;     // 总工时（小时）
}
