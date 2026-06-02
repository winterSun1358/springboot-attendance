package com.company.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EmployeeStatsDTO {
    private Long userId;
    private String username;
    private int checkinDays;
    private double totalHours;
}
