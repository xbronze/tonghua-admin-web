package com.tonghua.community.module.booking.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 核销请求。
 *
 * @author tonghua
 */
@Data
public class CheckinReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预约（与核销码二选一，优先使用）
     */
    private Long bookingId;

    /**
     * 核销码（扫码或手动输入，bookingId 为空时使用）
     */
    private String checkinCode;

    /**
     * 核销人
     */
    @NotNull(message = "核销人不能为空")
    private Long operatorId;

    /**
     * 核销人角色：TEACHER/OPERATOR
     */
    @NotNull(message = "核销人角色不能为空")
    private String operatorRole;

    /**
     * 核销方式：QR/NUM/MANUAL/BATCH
     */
    @NotNull(message = "核销方式不能为空")
    private String checkinType;

    /**
     * 是否后台代核销
     */
    private Integer proxyFlag;

    /**
     * 代核销原因
     */
    private String proxyReason;

}
