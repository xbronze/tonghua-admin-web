package com.tonghua.community.module.booking.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约实体 th_biz_booking
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_booking")
public class Booking extends ThBaseEntity {

    /**
     * 业务单号
     */
    private String bookingNo;

    /**
     * 账号所有者
     */
    private Long accountId;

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
     * 核销码（到店出示，老师扫码/输码核销）
     */
    private String checkinCode;

    /**
     * 幂等键
     */
    private String idemKey;

    /**
     * 课程日期
     */
    private LocalDate sessionDate;

}
