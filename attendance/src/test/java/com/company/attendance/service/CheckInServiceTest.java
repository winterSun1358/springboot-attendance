package com.company.attendance.service;

import com.company.attendance.entity.CheckIn;
import com.company.attendance.entity.CheckInType;
import com.company.attendance.exception.BusinessException;
import com.company.attendance.repository.CheckInRepository;
import com.company.attendance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * 打卡服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class CheckInServiceTest {

    @Mock
    private CheckInRepository checkInRepository;

    @Mock
    private UserRepository userRepository;

    private CheckInService checkInService;

    @BeforeEach
    void setUp() {
        checkInService = new CheckInService(checkInRepository, userRepository);
    }

    @Test
    void checkIn_WorkIn_ShouldSucceed() {
        Long userId = 1L;
        LocalDate today = LocalDate.now();

        when(checkInRepository.existsByUserIdAndCheckDateAndType(userId, today, CheckInType.WORK_IN))
                .thenReturn(false);
        when(checkInRepository.save(any(CheckIn.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CheckIn result = checkInService.checkIn(userId, CheckInType.WORK_IN);

        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getType()).isEqualTo(CheckInType.WORK_IN);
        assertThat(result.getCheckDate()).isEqualTo(today);
    }

    @Test
    void checkIn_DuplicateWorkIn_ShouldThrow() {
        Long userId = 1L;
        LocalDate today = LocalDate.now();

        when(checkInRepository.existsByUserIdAndCheckDateAndType(userId, today, CheckInType.WORK_IN))
                .thenReturn(true);

        assertThatThrownBy(() -> checkInService.checkIn(userId, CheckInType.WORK_IN))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("重复打卡");
    }

    @Test
    void checkIn_WorkOutWithoutWorkIn_ShouldThrow() {
        Long userId = 1L;
        LocalDate today = LocalDate.now();

        when(checkInRepository.existsByUserIdAndCheckDateAndType(userId, today, CheckInType.WORK_OUT))
                .thenReturn(false);
        when(checkInRepository.existsByUserIdAndCheckDateAndType(userId, today, CheckInType.WORK_IN))
                .thenReturn(false);

        assertThatThrownBy(() -> checkInService.checkIn(userId, CheckInType.WORK_OUT))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("需先完成上班打卡");
    }
}
