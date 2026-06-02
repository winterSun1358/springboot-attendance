package com.company.attendance.entity;

import com.company.attendance.enums.LeaveStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "t_leave")
@Data
public class Leave {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;
    @Column(nullable = false, length = 20)
    private String type;                // 请假类型：PERSONAL（事假）/SICK（病假）/ANNUAL（年假）/OTHER（其他）

    @Transient
    private String username;            // 申请人用户名（非持久化，查询时关联赋值，仅返回前端）

    @Column(name = "start_time", nullable = false)
    private LocalDate start;

    @Column(name = "end_time", nullable = false)
    private LocalDate end;

    @Column(length = 500)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private LeaveStatus status = LeaveStatus.PENDING;

    private Long approveBy;     // 审批人ID
    private String approveRemark;
    private LocalDateTime approveTime;
}