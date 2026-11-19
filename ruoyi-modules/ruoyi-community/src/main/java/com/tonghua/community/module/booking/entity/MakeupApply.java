package com.tonghua.community.module.booking.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 补核销申请实体 th_chk_makeup_apply
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_chk_makeup_apply")
public class MakeupApply extends ThBaseEntity {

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

}
