package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.StatDaily;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 经营日报视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = StatDaily.class)
public class StatDailyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 统计日期
     */
    private LocalDate statDate;

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 营收（分）
     */
    private Long revenueAmount;

    /**
     * 退款（分）
     */
    private Long refundAmount;

    /**
     * 订单数
     */
    private Integer orderCount;

    /**
     * 预约数
     */
    private Integer bookingCount;

    /**
     * 核销数
     */
    private Integer checkinCount;

    /**
     * 新增注册数
     */
    private Integer newAccountCount;

    /**
     * 佣金（分）
     */
    private Long commissionAmount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
