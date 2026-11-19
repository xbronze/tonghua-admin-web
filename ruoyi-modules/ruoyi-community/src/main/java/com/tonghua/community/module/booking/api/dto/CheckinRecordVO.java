package com.tonghua.community.module.booking.api.dto;

import com.tonghua.community.module.booking.entity.CheckinRecord;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 核销记录视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CheckinRecord.class)
public class CheckinRecordVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
