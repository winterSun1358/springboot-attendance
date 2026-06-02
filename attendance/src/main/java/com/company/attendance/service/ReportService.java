package com.company.attendance.service;

import com.company.attendance.dto.CheckInExcelDTO;
import com.company.attendance.entity.CheckIn;
import com.company.attendance.entity.CheckInType;
import com.company.attendance.entity.User;
import com.company.attendance.repository.CheckInRepository;
import com.company.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;

    // 日期格式化器（yyyy-MM-dd）
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    // 时间格式化器（HH:mm）
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /** 导出个人打卡 Excel，返回字节流及当月总时长 */
    public Map<String, Object> exportCheckInExcel(Long userId, LocalDateTime start, LocalDateTime end) throws Exception {
        // 1. 限制结束日期不能超过今日
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        if (end.isAfter(todayEnd)) {
            end = todayEnd;
        }

        // 2. 查询用户信息
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 3. 查询打卡记录（按时间排序）
        List<CheckIn> checkInList = checkInRepository.findByUserIdAndCheckTimeBetween(userId, start, end)
                .stream()
                .sorted(Comparator.comparing(CheckIn::getCheckTime))
                .collect(Collectors.toList());

        if (checkInList.isEmpty()) {
            throw new RuntimeException("当前时间范围内无打卡记录");
        }

        // 4. 按日期分组处理打卡记录
        Map<LocalDate, List<CheckIn>> checkInByDate = checkInList.stream()
                .collect(Collectors.groupingBy(checkIn -> checkIn.getCheckTime().toLocalDate()));

        // 5. 构建Excel数据列表 + 累计当月总时长
        List<CheckInExcelDTO> excelDTOList = new ArrayList<>();
        int totalMinutes = 0; // 累计当月总分钟数

        for (Map.Entry<LocalDate, List<CheckIn>> entry : checkInByDate.entrySet()) {
            LocalDate date = entry.getKey();
            List<CheckIn> dailyCheckIns = entry.getValue();

            CheckInExcelDTO dto = new CheckInExcelDTO();
            dto.setUsername(user.getUsername());
            dto.setCheckDate(date.format(DATE_FORMATTER));

            // 排序打卡记录（确保上班在前，下班在后）
            dailyCheckIns.sort(Comparator.comparing(CheckIn::getCheckTime));
            LocalTime checkInTime = null;
            LocalTime checkOutTime = null;

            if (dailyCheckIns.size() >= 1) {
                checkInTime = dailyCheckIns.get(0).getCheckTime().toLocalTime();
                dto.setCheckInTime(checkInTime.format(TIME_FORMATTER));
            }
            if (dailyCheckIns.size() >= 2) {
                checkOutTime = dailyCheckIns.get(1).getCheckTime().toLocalTime();
                dto.setCheckOutTime(checkOutTime.format(TIME_FORMATTER));
            }

            // 计算当日上班时长
            String duration = CheckInExcelDTO.calculateDuration(checkInTime, checkOutTime);
            dto.setWorkDuration(duration);
            excelDTOList.add(dto);

            // 累计当月总时长
            if (!duration.equals("00:00")) {
                String[] parts = duration.split(":");
                totalMinutes += Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
            }
        }

        // 6. 生成Excel文件
        byte[] excelBytes = generateExcel(excelDTOList);

        // 7. 计算当月总时长（HH:mm格式）
        String totalDuration = String.format("%02d:%02d", totalMinutes / 60, totalMinutes % 60);

        // 返回Excel字节流 + 当月总时长
        Map<String, Object> result = new HashMap<>();
        result.put("excelBytes", excelBytes);
        result.put("totalDuration", totalDuration);
        return result;
    }

    // 生成Excel文件（移除不需要的列）
    private byte[] generateExcel(List<CheckInExcelDTO> dataList) throws Exception {
        try (SXSSFWorkbook workbook = new SXSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            // 创建工作表
            Sheet sheet = workbook.createSheet("考勤报表");
            sheet.setDefaultColumnWidth(20); // 设置默认列宽

            // 创建表头样式（加粗、居中）
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // 创建数据样式（居中）
            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.CENTER);
            dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            // 表头内容（只保留需要的列）
            String[] headers = {"用户名", "打卡日期", "上班打卡时间", "下班打卡时间", "当日上班时长"};

            // 创建表头行
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // 填充数据行
            for (int i = 0; i < dataList.size(); i++) {
                CheckInExcelDTO dto = dataList.get(i);
                Row dataRow = sheet.createRow(i + 1);

                // 用户名
                Cell usernameCell = dataRow.createCell(0);
                usernameCell.setCellValue(dto.getUsername());
                usernameCell.setCellStyle(dataStyle);

                // 打卡日期
                Cell dateCell = dataRow.createCell(1);
                dateCell.setCellValue(dto.getCheckDate());
                dateCell.setCellStyle(dataStyle);

                // 上班打卡时间
                Cell checkInCell = dataRow.createCell(2);
                checkInCell.setCellValue(dto.getCheckInTime() != null ? dto.getCheckInTime() : "未打卡");
                checkInCell.setCellStyle(dataStyle);

                // 下班打卡时间
                Cell checkOutCell = dataRow.createCell(3);
                checkOutCell.setCellValue(dto.getCheckOutTime() != null ? dto.getCheckOutTime() : "未打卡");
                checkOutCell.setCellStyle(dataStyle);

                // 当日上班时长
                Cell durationCell = dataRow.createCell(4);
                durationCell.setCellValue(dto.getWorkDuration());
                durationCell.setCellStyle(dataStyle);
            }

            // 写入字节流
            workbook.write(out);
            return out.toByteArray();
        }
    }

    /* 管理员导出全员考勤 Excel，periodType: 1=月度, 2=季度, 3=年度 */
    public byte[] exportAllEmployeeExcel(int year, int periodType, Integer month) throws Exception {
        // 计算时间范围
        LocalDate start, end;
        if (periodType == 3) {
            start = LocalDate.of(year, 1, 1);
            end = LocalDate.of(year, 12, 31);
        } else if (periodType == 2 && month != null) {
            int qStart = (month - 1) / 3 * 3 + 1;
            start = LocalDate.of(year, qStart, 1);
            end = LocalDate.of(year, qStart + 2, 1).with(java.time.temporal.TemporalAdjusters.lastDayOfMonth());
        } else {
            int m = month != null ? month : 1;
            start = LocalDate.of(year, m, 1);
            end = YearMonth.of(year, m).atEndOfMonth();
        }

        List<User> employees = userRepository.findByRole("USER");
        LocalDateTime startDt = start.atStartOfDay();
        LocalDateTime endDt = end.atTime(LocalTime.MAX);

        try (SXSSFWorkbook workbook = new SXSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.CENTER);

            // 汇总 sheet
            Sheet summarySheet = workbook.createSheet("汇总");
            String[] sumHeaders = {"员工", "出勤天数", "总工时(h)"};
            Row sumHeader = summarySheet.createRow(0);
            for (int i = 0; i < sumHeaders.length; i++) {
                Cell cell = sumHeader.createCell(i);
                cell.setCellValue(sumHeaders[i]);
                cell.setCellStyle(headerStyle);
            }

            int sumRow = 1;
            for (User user : employees) {
                List<CheckIn> checkins = checkInRepository.findByUserIdAndCheckTimeBetween(
                        user.getId(), startDt, endDt);
                if (checkins.isEmpty()) continue;

                Map<LocalDate, List<CheckIn>> byDate = checkins.stream()
                        .collect(Collectors.groupingBy(CheckIn::getCheckDate));

                int days = 0;
                long totalMinutes = 0;
                for (List<CheckIn> daily : byDate.values()) {
                    LocalDateTime inTime = null, outTime = null;
                    for (CheckIn c : daily) {
                        if (c.getType() == CheckInType.WORK_IN) inTime = c.getCheckTime();
                        if (c.getType() == CheckInType.WORK_OUT) outTime = c.getCheckTime();
                    }
                    if (inTime != null && outTime != null) {
                        days++;
                        totalMinutes += Duration.between(inTime, outTime).toMinutes();
                    }
                }

                Row row = summarySheet.createRow(sumRow++);
                row.createCell(0).setCellValue(user.getUsername());
                row.getCell(0).setCellStyle(dataStyle);
                row.createCell(1).setCellValue(days);
                row.getCell(1).setCellStyle(dataStyle);
                row.createCell(2).setCellValue(String.format("%.1f", totalMinutes / 60.0));
                row.getCell(2).setCellStyle(dataStyle);

                // 每个员工单独 sheet
                Sheet empSheet = workbook.createSheet(user.getUsername());
                String[] empHeaders = {"日期", "上班打卡", "下班打卡", "工时(h)"};
                Row empH = empSheet.createRow(0);
                for (int i = 0; i < empHeaders.length; i++) {
                    Cell cell = empH.createCell(i);
                    cell.setCellValue(empHeaders[i]);
                    cell.setCellStyle(headerStyle);
                }

                int r = 1;
                for (Map.Entry<LocalDate, List<CheckIn>> entry : byDate.entrySet()) {
                    LocalDateTime inTime = null, outTime = null;
                    for (CheckIn c : entry.getValue()) {
                        if (c.getType() == CheckInType.WORK_IN) inTime = c.getCheckTime();
                        if (c.getType() == CheckInType.WORK_OUT) outTime = c.getCheckTime();
                    }
                    Row row2 = empSheet.createRow(r++);
                    row2.createCell(0).setCellValue(entry.getKey().format(DATE_FORMATTER));
                    row2.createCell(1).setCellValue(inTime != null ? inTime.toLocalTime().format(TIME_FORMATTER) : "未打卡");
                    row2.createCell(2).setCellValue(outTime != null ? outTime.toLocalTime().format(TIME_FORMATTER) : "未打卡");
                    double hrs = (inTime != null && outTime != null) ? Duration.between(inTime, outTime).toMinutes() / 60.0 : 0;
                    row2.createCell(3).setCellValue(String.format("%.1f", hrs));
                }
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }
}