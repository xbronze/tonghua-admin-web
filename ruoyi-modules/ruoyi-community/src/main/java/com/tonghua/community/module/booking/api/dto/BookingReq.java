package com.tonghua.community.module.booking.api.dto;

import com.tonghua.community.module.booking.entity.Booking;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 预约新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Booking.class, reverseConvertGenerate = false)
public class BookingReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 业务单号
     */
    private String bookingNo;

    @NotNull(message = "账号所有者不能为空")
    /**
     * 账号所有者
     */
    private Long accountId;

    @NotNull(message = "时段/课次不能为空")
    /**
     * 时段/课次
     */
    private Long sessionId;

    @NotNull(message = "课程不能为空")
    /**
     * 课程
     */
    private Long courseId;

    /**
     * 班期
     */
    private Long termId;

    @NotBlank(message = "来源：DROP_IN/TERM不能为空")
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

}
