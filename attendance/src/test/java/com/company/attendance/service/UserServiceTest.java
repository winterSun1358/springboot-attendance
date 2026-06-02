package com.company.attendance.service;

import com.company.attendance.entity.User;
import com.company.attendance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 用户服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void findByUsername_WhenUserExists_ShouldReturnUser() {
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("test_user");
        mockUser.setPassword("encoded_pwd");
        mockUser.setRole("USER");

        when(userRepository.findByUsername("test_user")).thenReturn(Optional.of(mockUser));

        User result = userService.findByUsername("test_user");
        assertThat(result.getUsername()).isEqualTo("test_user");
        assertThat(result.getRole()).isEqualTo("USER");
    }

    @Test
    void findByUsername_WhenUserNotExists_ShouldThrowException() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findByUsername("unknown"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void createUser_ShouldEncodePasswordAndSave() {
        when(userRepository.existsByUsername("new_user")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser("new_user", "raw_password", "USER");

        assertThat(result.getUsername()).isEqualTo("new_user");
        assertThat(result.getPassword()).isNotEqualTo("raw_password"); // 密码已加密
        assertThat(result.getRole()).isEqualTo("USER");
    }

    @Test
    void existsByUsername_ShouldDelegateToRepository() {
        when(userRepository.existsByUsername("existing")).thenReturn(true);
        assertThat(userService.existsByUsername("existing")).isTrue();

        when(userRepository.existsByUsername("new")).thenReturn(false);
        assertThat(userService.existsByUsername("new")).isFalse();
    }

    @Test
    void loadUserByUsername_WhenUserNotExists_ShouldThrowUsernameNotFoundException() {
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.loadUserByUsername("ghost"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
