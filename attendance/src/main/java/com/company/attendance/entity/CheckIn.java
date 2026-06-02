package com.company.attendance.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_checkin")
@Data
public class CheckIn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "check_time")
    private LocalDateTime checkTime;

    @Enumerated(EnumType.STRING)
    private CheckInType type; // 打卡类型（WORK_IN/WORK_OUT）

    private LocalDate checkDate;
}