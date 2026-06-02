package com.company.attendance.controller;

import com.company.attendance.entity.User;
import com.company.attendance.service.ReportService;
import com.company.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final UserService userService;

    /* 导出个人月度打卡 Excel */
    @GetMapping("/checkin/excel")
    public ResponseEntity<byte[]> exportCheckIn(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            Authentication auth) throws Exception {

        String username = auth.getName();   // ① 只拿用户名
        User user = (User) userService.loadUserByUsername(username); // ② 重新查实体
        // 限制结束日期不能超过今日
        LocalDate today = LocalDate.now();
        if (end.isAfter(today)) {
            end = today;
        }
        // 将LocalDate转换为LocalDateTime（补充时间：start设为00:00:00，end设为23:59:59）
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);
        Map<String, Object> result = reportService.exportCheckInExcel(user.getId(), startDateTime, endDateTime);
        byte[] excelBytes = (byte[]) result.get("excelBytes"); // 从Map中提取byte[]

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=checkin.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }
}