package com.company.attendance.controller;

import com.company.attendance.entity.User;
import com.company.attendance.exception.BusinessException;
import com.company.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/info")
    public User getUserInfo(Authentication auth) {
        String username = auth.getName();
        return (User) userService.loadUserByUsername(username);
    }

    @PutMapping("/password")
    public Map<String, String> changePassword(@RequestBody Map<String, String> params, Authentication auth) {
        String username = auth.getName();
        User user = userService.findByUsername(username);
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.save(user);
        return Map.of("message", "密码修改成功");
    }
}