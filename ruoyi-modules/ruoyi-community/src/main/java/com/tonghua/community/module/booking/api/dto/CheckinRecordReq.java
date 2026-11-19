package com.tonghua.community.module.booking.api.dto;

import com.tonghua.community.module.booking.entity.CheckinRecord;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 核销记录新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CheckinRecord.class, reverseConvertGenerate = false)
public class CheckinRecordReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "核销业务类型不能为空")
    /**
     * 核销业务类型
     */
    private String bizType;

    @NotNull(message = "业务 ID不能为空")
    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 预约 ID
     */
    private Long bookingId;

    /**
     * 时段
     */
    private Long sessionId;

    /**
     * 学员账号
     */
    private Long accountId;

    /**
     * 关联上课人
     */
    private Long relatedId;

    /**
     * 关联人姓名
     */
    private String relatedName;

    @NotNull(message = "核销人不能为空")
    /**
     * 核销人
     */
    private Long operatorId;

    @NotBlank(message = "核销人角色不能为空")
    /**
     * 核销人角色
     */
    private String operatorRole;

    @NotBlank(message = "核销方式不能为空")
    /**
     * 核销方式
     */
    private String checkinType;

    @NotNull(message = "核销时间不能为空")
    /**
     * 核销时间
     */
    private LocalDateTime checkinAt;

    /**
     * 是否后台代核销
     */
    private Integer proxyFlag;

    /**
     * 代核销原因
     */
    private String proxyReason;

}
