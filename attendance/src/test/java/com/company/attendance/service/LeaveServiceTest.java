package com.company.attendance.service;

import com.company.attendance.dto.LeaveAskDto;
import com.company.attendance.entity.Leave;
import com.company.attendance.entity.User;
import com.company.attendance.enums.LeaveStatus;
import com.company.attendance.repository.LeaveRepository;
import com.company.attendance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 请假服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class LeaveServiceTest {

    @Mock
    private LeaveRepository leaveRepository;

    @Mock
    private UserRepository userRepository;

    private LeaveService leaveService;

    @BeforeEach
    void setUp() {
        leaveService = new LeaveService(leaveRepository, userRepository);
    }

    @Test
    void ask_ShouldCreateLeaveRequest() {
        LeaveAskDto dto = new LeaveAskDto();
        dto.setType("SICK");
        dto.setStart(LocalDate.of(2026, 6, 1));
        dto.setEnd(LocalDate.of(2026, 6, 3));
        dto.setReason("身体不适");

        when(leaveRepository.save(any(Leave.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Leave result = leaveService.ask(dto, 1L);

        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getType()).isEqualTo("SICK");
        assertThat(result.getStatus()).isEqualTo(LeaveStatus.PENDING);
    }

    @Test
    void approve_ShouldUpdateStatus() {
        Leave existingLeave = new Leave();
        existingLeave.setId(1L);
        existingLeave.setUserId(2L);
        existingLeave.setStatus(LeaveStatus.PENDING);

        when(leaveRepository.findById(1L)).thenReturn(Optional.of(existingLeave));
        when(leaveRepository.save(any(Leave.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Leave result = leaveService.approve(1L, true, 3L, "同意");

        assertThat(result.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(result.getApproveBy()).isEqualTo(3L);
        assertThat(result.getApproveRemark()).isEqualTo("同意");
    }

    @Test
    void approve_Reject_ShouldUpdateStatus() {
        Leave existingLeave = new Leave();
        existingLeave.setId(2L);
        existingLeave.setStatus(LeaveStatus.PENDING);

        when(leaveRepository.findById(2L)).thenReturn(Optional.of(existingLeave));
        when(leaveRepository.save(any(Leave.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Leave result = leaveService.approve(2L, false, 3L, "理由不充分");

        assertThat(result.getStatus()).isEqualTo(LeaveStatus.REJECTED);
    }

    @Test
    void approve_LeaveNotFound_ShouldThrow() {
        when(leaveRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> leaveService.approve(999L, true, 1L, ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("不存在");
    }

    @Test
    void listPending_ShouldIncludeUsernames() {
        Leave leave1 = new Leave();
        leave1.setId(1L);
        leave1.setUserId(2L);
        leave1.setStatus(LeaveStatus.PENDING);

        Leave leave2 = new Leave();
        leave2.setId(2L);
        leave2.setUserId(3L);
        leave2.setStatus(LeaveStatus.PENDING);

        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("员工A");

        User user3 = new User();
        user3.setId(3L);
        user3.setUsername("员工B");

        when(leaveRepository.findByStatusOrderByIdDesc(LeaveStatus.PENDING))
                .thenReturn(List.of(leave1, leave2));
        when(userRepository.findById(2L)).thenReturn(Optional.of(user2));
        when(userRepository.findById(3L)).thenReturn(Optional.of(user3));

        List<Leave> result = leaveService.listPending();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUsername()).isEqualTo("员工A");
        assertThat(result.get(1).getUsername()).isEqualTo("员工B");
    }
}
