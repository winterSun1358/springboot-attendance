package com.company.attendance.controller;

import com.company.attendance.dto.LeaveAskDto;
import com.company.attendance.entity.Leave;
import com.company.attendance.entity.User;
import com.company.attendance.service.LeaveService;
import com.company.attendance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private final UserService userService;   // 注入

    /* 提交请假 */
    @PostMapping
    public Leave ask(@Valid @RequestBody LeaveAskDto dto, Authentication auth) {
        String username = auth.getName();
        User user = (User) userService.loadUserByUsername(username);
        return leaveService.ask(dto, user.getId());
    }

    /* 个人记录 */
    @GetMapping
    public List<Leave> my(Authentication auth) {
        String username = auth.getName();
        User user = (User) userService.loadUserByUsername(username);
        return leaveService.listByUser(user.getId());
    }

    /* 审批（管理员） */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/approve")
    public Leave approve(@PathVariable Long id,
                         @RequestParam boolean pass,
                         @RequestParam(required = false) String remark,
                         Authentication auth) {
        String username = auth.getName();
        User user = (User) userService.loadUserByUsername(username);
        return leaveService.approve(id, pass, user.getId(), remark);
    }

    /* 待审批列表（管理员） */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public List<Leave> pending() {
        return leaveService.listPending();
    }
}