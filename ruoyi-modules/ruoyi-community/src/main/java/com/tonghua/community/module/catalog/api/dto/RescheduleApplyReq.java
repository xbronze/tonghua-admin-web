package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.RescheduleApply;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 调课申请新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = RescheduleApply.class, reverseConvertGenerate = false)
public class RescheduleApplyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "原时段不能为空")
    /**
     * 原时段
     */
    private Long sessionId;

    @NotNull(message = "申请老师不能为空")
    /**
     * 申请老师
     */
    private Long teacherId;

    @NotBlank(message = "调课原因不能为空")
    /**
     * 调课原因
     */
    private String reason;

    @NotNull(message = "期望日期不能为空")
    /**
     * 期望日期
     */
    private LocalDate expectDate;

    @NotNull(message = "期望开始不能为空")
    /**
     * 期望开始
     */
    private LocalTime expectStart;

    @NotNull(message = "期望结束不能为空")
    /**
     * 期望结束
     */
    private LocalTime expectEnd;

    /**
     * 受影响预约数
     */
    private Integer affectedCount;

    /**
     * 状态：PENDING/APPROVED/REJECTED
     */
    private String status;

    /**
     * 审核人
     */
    private Long auditBy;

    /**
     * 审核时间
     */
    private LocalDateTime auditAt;

    /**
     * 审核意见
     */
    private String auditRemark;

}
