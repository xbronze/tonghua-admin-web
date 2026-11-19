package com.tonghua.community.module.booking.api.dto;

import com.tonghua.community.module.booking.entity.MakeupApply;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 补核销申请新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MakeupApply.class, reverseConvertGenerate = false)
public class MakeupApplyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "预约不能为空")
    /**
     * 预约
     */
    private Long bookingId;

    @NotNull(message = "申请老师不能为空")
    /**
     * 申请老师
     */
    private Long teacherId;

    @NotBlank(message = "补核销原因不能为空")
    /**
     * 补核销原因
     */
    private String reason;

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
