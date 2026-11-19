package com.tonghua.community.module.booking.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 核销记录实体 th_chk_record
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_chk_record")
public class CheckinRecord extends ThBaseEntity {

    /**
     * 核销业务类型
     */
    private String bizType;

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

    /**
     * 核销人
     */
    private Long operatorId;

    /**
     * 核销人角色
     */
    private String operatorRole;

    /**
     * 核销方式
     */
    private String checkinType;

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
