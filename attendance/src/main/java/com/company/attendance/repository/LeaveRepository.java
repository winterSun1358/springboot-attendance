package com.company.attendance.repository;

import com.company.attendance.entity.Leave;
import com.company.attendance.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {

    /* 个人请假记录倒序 */
    List<Leave> findByUserIdOrderByIdDesc(Long userId);

    /* 审批页面：按状态查询 */
    List<Leave> findByStatusOrderByIdDesc(LeaveStatus status);
}