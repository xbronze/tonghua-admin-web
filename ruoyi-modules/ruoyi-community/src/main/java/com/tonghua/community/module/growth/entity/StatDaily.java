package com.tonghua.community.module.growth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 经营日报实体 th_biz_stat_daily
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_stat_daily")
public class StatDaily extends ThBaseEntity {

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

}
