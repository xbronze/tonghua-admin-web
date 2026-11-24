package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 券模板实体 th_biz_coupon_template
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_coupon_template")
public class CouponTemplate extends ThBaseEntity {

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
     * 领取后有效天数
     */
    private Integer validDays;

    /**
     * 固定有效期起
     */
    private LocalDateTime validFrom;

    /**
     * 固定有效期止
     */
    private LocalDateTime validTo;

    /**
     * 适用范围
     */
    private String applyScope;

    /**
     * 赠品说明（赠品券使用）
     */
    private String giftDesc;

    /**
     * 是否开放用户自助领取：0否 1是
     */
    private Integer claimFlag;

    /**
     * 是否新用户注册自动发放：0否 1是
     */
    private Integer newUserFlag;

    /**
     * 是否邀请新人奖励券：0否 1是
     */
    private Integer inviteFlag;

    /**
     * 每人限领数量（自助领取）
     */
    private Integer perUserLimit;

    /**
     * 限定可领取社区；空不限
     */
    private Long claimCommunityId;

    /**
     * 发放总量
     */
    private Integer totalQty;

    /**
     * 已发放数
     */
    private Integer issuedQty;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

}
