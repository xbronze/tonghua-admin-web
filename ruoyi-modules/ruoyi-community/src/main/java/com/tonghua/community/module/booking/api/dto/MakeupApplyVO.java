package com.tonghua.community.module.booking.api.dto;

import com.tonghua.community.module.booking.entity.MakeupApply;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 补核销申请视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MakeupApply.class)
public class MakeupApplyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 预约
     */
    private Long bookingId;

    /**
     * 申请老师
     */
    private Long teacherId;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
