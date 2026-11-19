package com.tonghua.community.module.catalog.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 调课申请提交请求。
 *
 * @author tonghua
 */
@Data
public class RescheduleSubmitReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 原时段
     */
    @NotNull(message = "原时段不能为空")
    private Long sessionId;

    /**
     * 申请老师
     */
    @NotNull(message = "申请老师不能为空")
    private Long teacherId;

    /**
     * 调课原因
     */
    @NotBlank(message = "调课原因不能为空")
    private String reason;

    /**
     * 期望日期
     */
    @NotNull(message = "期望日期不能为空")
    private LocalDate expectDate;

    /**
     * 期望开始时刻
     */
    @NotNull(message = "期望开始时刻不能为空")
    private LocalTime expectStart;

    /**
     * 期望结束时刻
     */
    @NotNull(message = "期望结束时刻不能为空")
    private LocalTime expectEnd;

}
