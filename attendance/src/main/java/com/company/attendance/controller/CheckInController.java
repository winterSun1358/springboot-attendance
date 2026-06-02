package com.company.attendance.controller;

import com.company.attendance.entity.CheckIn;
import com.company.attendance.entity.CheckInType;
import com.company.attendance.entity.User;          // ① 引入自己的 User
import com.company.attendance.service.CheckInService;
import com.company.attendance.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/checkin")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;
    private final UserService userService;

    /* 打卡 */
    @PostMapping
    public CheckIn checkIn(@RequestBody Map<String, String> params, Authentication auth) {
        try {
            // 1. 获取当前登录用户
            String username = auth.getName();
            User user = (User) userService.loadUserByUsername(username);

            // 2. 获取前端传递的打卡类型（WORK_IN/WORK_OUT）
            String typeStr = params.get("type");
            CheckInType type = CheckInType.valueOf(typeStr);

            // 3. 调用Service完成打卡
            return checkInService.checkIn(user.getId(), type);
        }catch (IllegalArgumentException e) {
            // 类型参数错误
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "打卡类型错误");
        } catch (RuntimeException e) {
            // 重复打卡等业务异常
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    /* 查询 */
    @GetMapping
    public List<CheckIn> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            Authentication auth) {
        String username = auth.getName();
        User user = (User) userService.loadUserByUsername(username);
        // 设置默认时间范围：近一个月的起始时间（00:00:00）到当前时间
        LocalDateTime defaultStart = LocalDateTime.now().minusMonths(1).with(LocalTime.MIN);
        LocalDateTime defaultEnd = LocalDateTime.now().with(LocalTime.MAX);

        return checkInService.list(
                user.getId(),
                start != null ? start : defaultStart,
                end != null ? end : defaultEnd);

    }
}