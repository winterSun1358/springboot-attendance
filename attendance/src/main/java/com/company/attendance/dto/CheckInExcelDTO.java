package com.company.attendance.dto;

import lombok.Data;
import java.time.LocalTime;
import java.time.Duration;

@Data
public class CheckInExcelDTO {
    // 用户名
    private String username;
    // 日期（格式：yyyy-MM-dd）
    private String checkDate;
    // 上班打卡时间（格式：HH:mm）
    private String checkInTime;
    // 下班打卡时间（格式：HH:mm）
    private String checkOutTime;
    // 当日上班总时长（格式：HH:mm）
    private String workDuration;

    // 计算单个日期的上班时长（传入上班/下班时间，返回HH:mm格式）
    public static String calculateDuration(LocalTime checkIn, LocalTime checkOut) {
        if (checkIn == null || checkOut == null) {
            return "00:00";
        }
        Duration duration = Duration.between(checkIn, checkOut);
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return String.format("%02d:%02d", hours, minutes);
    }

}