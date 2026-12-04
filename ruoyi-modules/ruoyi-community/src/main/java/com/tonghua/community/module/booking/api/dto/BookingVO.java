package com.tonghua.community.module.booking.api.dto;

import com.tonghua.community.module.booking.entity.Booking;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 预约视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Booking.class)
public class BookingVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 业务单号
     */
    private String bookingNo;

    /**
     * 核销码（到店出示）
     */
    private String checkinCode;

    /**
     * 账号所有者
     */
    private Long accountId;

    /**
     * 账号姓名（列表展示用，非持久化）
     */
    private String accountName;

    /**
     * 时段/课次
     */
    private Long sessionId;

    /**
     * 课程
     */
    private Long courseId;

    /**
     * 班期
     */
    private Long termId;

    /**
     * 来源：DROP_IN/TERM
     */
    private String source;

    /**
     * 使用的权益账户
     */
    private Long assetId;

    /**
     * 冻结单
     */
    private Long freezeId;

    /**
     * 是否 0 元课
     */
    private Integer freeFlag;

    /**
     * 关联上课人
     */
    private Long relatedId;

    /**
     * 关联人姓名
     */
    private String relatedName;

    /**
     * 关联人类型
     */
    private String relatedType;

    /**
     * 状态：BOOKED/COMPLETED/CANCELLED/NO_SHOW/ABSENT
     */
    private String status;

    /**
     * 取消时间
     */
    private LocalDateTime cancelAt;

    /**
     * 取消方
     */
    private String cancelType;

    /**
     * 核销时间
     */
    private LocalDateTime checkinAt;

    /**
     * 幂等键
     */
    private String idemKey;

    /**
     * 课程日期
     */
    private LocalDate sessionDate;

    /**
     * 课程名称（列表展示用，非持久化）
     */
    private String courseName;

    /**
     * 课次开始时间（列表展示用，非持久化）
     */
    private LocalTime sessionStartTime;

    /**
     * 课次结束时间（列表展示用，非持久化）
     */
    private LocalTime sessionEndTime;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
