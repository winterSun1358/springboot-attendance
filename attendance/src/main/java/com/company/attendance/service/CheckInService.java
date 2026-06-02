package com.company.attendance.service;

import com.company.attendance.dto.EmployeeStatsDTO;
import com.company.attendance.entity.CheckIn;
import com.company.attendance.entity.CheckInType;
import com.company.attendance.entity.User;
import com.company.attendance.exception.BusinessException;
import com.company.attendance.repository.CheckInRepository;
import com.company.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CheckInService {

    private final CheckInRepository checkInRepository;
    private final UserRepository userRepository;

    /* 打卡 */
    public CheckIn checkIn(Long userId, CheckInType type) {
        // 校验当前日期
        LocalDate today = LocalDate.now();
        LocalDate checkDate = LocalDateTime.now().toLocalDate();

        // 若后端接收的打卡时间不是今日，直接抛出异常
        if (!checkDate.equals(today)) {
            throw new BusinessException("仅能打卡当日！");
        }
        // 2. 核心校验：今日该类型是否已打卡
        boolean exists = checkInRepository.existsByUserIdAndCheckDateAndType(userId, today, type);
        if (exists) {
            throw new BusinessException("今日已完成" + (type == CheckInType.WORK_IN ? "上班" : "下班") + "打卡，不可重复打卡");
        }
        // 3. 特殊校验：下班打卡需先完成上班打卡
        if (type == CheckInType.WORK_OUT) {
            boolean workInExists = checkInRepository.existsByUserIdAndCheckDateAndType(userId, today, CheckInType.WORK_IN);
            if (!workInExists) {
                throw new BusinessException("需先完成上班打卡，才能进行下班打卡");
            }
        }
        CheckIn c = new CheckIn();
        c.setUserId(userId);
        c.setCheckTime(LocalDateTime.now());
        c.setCheckDate(today); // 新增：打卡日期
        c.setType(type);
        return checkInRepository.save(c);
    }

    /* 查询某段时间打卡记录 */
    public List<CheckIn> list(Long userId, LocalDateTime start, LocalDateTime end) {
        return checkInRepository.findByUserIdAndCheckTimeBetween(
                userId,
                start,
                end);
    }

    /* 全员月度考勤统计 */
    public List<EmployeeStatsDTO> getMonthlyStats(int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        List<User> employees = userRepository.findByRole("USER");
        List<EmployeeStatsDTO> stats = new ArrayList<>();

        for (User user : employees) {
            List<CheckIn> checkins = checkInRepository.findByUserIdAndCheckDateBetween(
                    user.getId(), start, end);

            // 按日期分组
            Map<LocalDate, List<CheckIn>> byDate = new TreeMap<>();
            for (CheckIn c : checkins) {
                byDate.computeIfAbsent(c.getCheckDate(), k -> new ArrayList<>()).add(c);
            }

            int days = 0;
            long totalMinutes = 0;
            for (List<CheckIn> daily : byDate.values()) {
                LocalDateTime in = null, out = null;
                for (CheckIn c : daily) {
                    if (c.getType() == CheckInType.WORK_IN) in = c.getCheckTime();
                    if (c.getType() == CheckInType.WORK_OUT) out = c.getCheckTime();
                }
                if (in != null && out != null) {
                    days++;
                    totalMinutes += java.time.Duration.between(in, out).toMinutes();
                }
            }

            stats.add(new EmployeeStatsDTO(user.getId(), user.getUsername(), days, Math.round(totalMinutes / 6.0) / 10.0));
        }

        stats.sort((a, b) -> Double.compare(b.getTotalHours(), a.getTotalHours()));
        return stats;
    }
}