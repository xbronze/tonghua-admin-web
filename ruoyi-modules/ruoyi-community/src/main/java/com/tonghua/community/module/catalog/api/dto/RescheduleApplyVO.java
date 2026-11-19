package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.RescheduleApply;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 调课申请视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = RescheduleApply.class)
public class RescheduleApplyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 原时段
     */
    private Long sessionId;

    /**
     * 申请老师
     */
    private Long teacherId;

    /**
     * 调课原因
     */
    private String reason;

    /**
     * 期望日期
     */
    private LocalDate expectDate;

    /**
     * 期望开始
     */
    private LocalTime expectStart;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
