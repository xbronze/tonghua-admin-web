package com.tonghua.community.module.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 调课申请实体 th_biz_reschedule_apply
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_reschedule_apply")
public class RescheduleApply extends ThBaseEntity {

    /**
     * 原课次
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

}
