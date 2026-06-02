package com.company.attendance.repository;

import com.company.attendance.entity.CheckIn;
import com.company.attendance.entity.CheckInType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CheckInRepository extends JpaRepository<CheckIn, Long> {

    /* 个人某时间段打卡记录，用于报表导出 */
    List<CheckIn> findByUserIdAndCheckTimeBetween(Long userId,
                                                  LocalDateTime start,
                                                  LocalDateTime end);
    // 校验今日该类型是否已打卡
    boolean existsByUserIdAndCheckDateAndType(Long userId, LocalDate checkDate, CheckInType type);

    // 按日期范围查询打卡记录（管理员用）
    List<CheckIn> findByUserIdAndCheckDateBetween(Long userId, LocalDate start, LocalDate end);
}