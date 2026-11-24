package com.tonghua.community.module.trade.api.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户可领取券模板视图对象。
 *
 * @author tonghua
 */
@Data
public class CouponClaimableVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 券模板 ID
     */
    private Long templateId;

    /**
     * 券名称
     */
    private String name;

    /**
     * 类型：FULL_CUT/DISCOUNT/GIFT
     */
    private String couponType;

    /**
     * 面额（分）
     */
    private Long faceValue;

    /**
     * 折扣率
     */
    private BigDecimal discountRate;

    /**
     * 使用门槛（分）
     */
    private Long thresholdAmount;

    /**
     * 适用范围
     */
    private String applyScope;

    /**
     * 赠品说明
     */
    private String giftDesc;

    /**
     * 领取后有效天数
     */
    private Integer validDays;

    /**
     * 固定有效期止
     */
    private LocalDateTime validTo;

    /**
     * 每人限领数量
     */
    private Integer perUserLimit;

    /**
     * 当前用户已领取数量
     */
    private Integer claimedQty;

    /**
     * 当前是否还可领取
     */
    private Boolean claimable;

}
