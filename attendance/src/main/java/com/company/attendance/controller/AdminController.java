package com.company.attendance.controller;

import com.company.attendance.dto.EmployeeStatsDTO;
import com.company.attendance.entity.CheckIn;
import com.company.attendance.entity.User;
import com.company.attendance.repository.UserRepository;
import com.company.attendance.service.CheckInService;
import com.company.attendance.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final CheckInService checkInService;
    private final ReportService reportService;

    /* 获取所有员工列表 */
    @GetMapping("/employees")
    public List<User> listEmployees() {
        return userRepository.findByRole("USER");
    }

    /* 查看某员工打卡记录 */
    @GetMapping("/employees/{id}/checkins")
    public List<CheckIn> employeeCheckins(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        LocalDateTime startDt = (start != null ? start : LocalDate.now().minusMonths(1)).atStartOfDay();
        LocalDateTime endDt = (end != null ? end : LocalDate.now()).atTime(LocalTime.MAX);
        return checkInService.list(id, startDt, endDt);
    }

    /* 全员月度考勤统计 */
    @GetMapping("/attendance/stats")
    public List<EmployeeStatsDTO> attendanceStats(@RequestParam int year, @RequestParam int month) {
        return checkInService.getMonthlyStats(year, month);
    }

    /* 导出全员考勤 Excel */
    @GetMapping("/attendance/export")
    public ResponseEntity<byte[]> export(
            @RequestParam int year,
            @RequestParam int period,
            @RequestParam(required = false) Integer month) throws Exception {
        byte[] excel = reportService.exportAllEmployeeExcel(year, period, month);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendance_report.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }
}
