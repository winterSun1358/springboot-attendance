package com.company.attendance.service;

import com.company.attendance.dto.LeaveAskDto;
import com.company.attendance.entity.Leave;
import com.company.attendance.entity.User;
import com.company.attendance.enums.LeaveStatus;
import com.company.attendance.repository.LeaveRepository;
import com.company.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final UserRepository userRepository; // 新增：注入UserRepository（需确保项目中有该Bean）


    /* 提交请假申请 */
    public Leave ask(LeaveAskDto dto, Long userId) {
        Leave leave = new Leave();
        leave.setUserId(userId);

        leave.setType(dto.getType());

        leave.setStart(dto.getStart());
        leave.setEnd(dto.getEnd());
        leave.setReason(dto.getReason());
        leave.setStatus(LeaveStatus.PENDING);
        return leaveRepository.save(leave);
    }

    /* 审批 */
    public Leave approve(Long leaveId, boolean pass, Long adminId, String remark) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException("记录不存在"));
        leave.setStatus(pass ? LeaveStatus.APPROVED : LeaveStatus.REJECTED);
        leave.setApproveBy(adminId);
        leave.setApproveRemark(remark);
        leave.setApproveTime(LocalDateTime.now());
        return leaveRepository.save(leave);
    }

    /* 个人记录 */
    public List<Leave> listByUser(Long userId) {
        return leaveRepository.findByUserIdOrderByIdDesc(userId);
    }

    /* 待审批列表（新增：关联查询申请人用户名） */
    public List<Leave> listPending() {
        // 1. 查询所有待审批申请
        List<Leave> pendingLeaves = leaveRepository.findByStatusOrderByIdDesc(LeaveStatus.PENDING);

        // 2. 为每个申请补充申请人用户名
        pendingLeaves.forEach(leave -> {
            // 根据userId查询用户信息
            User user = userRepository.findById(leave.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("申请人不存在，ID：" + leave.getUserId()));
            // 给Leave的username字段赋值（Transient字段，仅返回前端用）
            leave.setUsername(user.getUsername());
        });

        return pendingLeaves;
    }
}