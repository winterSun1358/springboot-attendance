package com.company.attendance;

import com.company.attendance.entity.User;
import com.company.attendance.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 应用上下文加载测试
 */
@SpringBootTest
@ActiveProfiles("test")
class AttendanceApplicationTests {

    @Autowired
    private UserRepository userRepository;

    @Test
    void contextLoads() {
        // 验证 Spring 上下文能正常启动
        assertThat(userRepository).isNotNull();
    }

    @Test
    void testCreateAndFindUser() {
        User user = new User();
        user.setUsername("test_user");
        user.setPassword("encoded_password");
        user.setRole("USER");
        userRepository.save(user);

        User found = userRepository.findByUsername("test_user").orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getUsername()).isEqualTo("test_user");
        assertThat(found.getRole()).isEqualTo("USER");
    }
}
