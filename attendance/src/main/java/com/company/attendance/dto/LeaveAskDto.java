package com.company.attendance.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LeaveAskDto {
    @NotNull(message = "请假类型不能为空")
    private String type;

    /** 请假开始时间 */
    @NotNull(message = "开始时间不能为空")
    private LocalDate start;

    /** 请假结束时间 */
    @NotNull(message = "结束时间不能为空")
    private LocalDate end;

    /** 请假原因 */
    @NotNull(message = "请假理由不能为空")
    private String reason;

    private String remark;
}