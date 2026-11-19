package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.StatDaily;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 经营日报新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = StatDaily.class, reverseConvertGenerate = false)
public class StatDailyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "统计日期不能为空")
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
