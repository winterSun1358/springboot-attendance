package com.company.attendance.controller;

import com.company.attendance.dto.LoginDto;
import com.company.attendance.entity.User;
import com.company.attendance.util.JwtUtil;
import com.company.attendance.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public String register(@RequestParam @NotBlank(message = "用户名不能为空") String username,
                           @RequestParam @NotBlank(message = "密码不能为空")
                           @Size(min = 6, message = "密码长度不能少于6位") String password,
                           @RequestParam(defaultValue = "USER")
                               @Pattern(regexp = "^(USER|ADMIN)$", message = "角色只能是USER或ADMIN") String role) {
        // 检查用户名是否已存在
        if (userService.existsByUsername(username)) {
            throw new RuntimeException("用户名已被占用");
        }
        userService.createUser(username, password, role);
        return "注册成功";
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@Valid @RequestBody LoginDto dto) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        } catch (BadCredentialsException | UsernameNotFoundException e) {
            // 用户名或密码错误 → 401 + 自定义消息
            return ResponseEntity.status(401).body(Map.of("message", "用户名或密码错误"));
        }

        var user = userService.loadUserByUsername(dto.getUsername());
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return ResponseEntity.ok(Map.of("token", token));
    }
    // ========== 新增getUserInfo接口 ==========
    @GetMapping("/getUserInfo")  // 方法级别路径，与前端请求匹配
    public ResponseEntity<User> getUserInfo(@RequestParam String username) {  // 接收前端传递的username参数
        User user = userService.findByUsername(username);  // 调用Service查询用户
        return ResponseEntity.ok(user);  // 返回用户信息
    }


}