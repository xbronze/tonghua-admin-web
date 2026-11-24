package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户券实体 th_biz_coupon
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_coupon")
public class Coupon extends ThBaseEntity {

    /**
     * 券码
     */
    private String couponNo;

    /**
     * 模板 ID
     */
    private Long templateId;

    /**
     * 持有账号
     */
    private Long accountId;

    /**
     * 类型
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
     * 门槛（分）
     */
    private Long thresholdAmount;

    /**
     * 生效时间
     */
    private LocalDateTime validFrom;

    /**
     * 失效时间
     */
    private LocalDateTime validTo;

    /**
     * 状态
     */
    private String status;

    /**
     * 锁定的订单号
     */
    private String lockedOrderNo;

    /**
     * 使用时间
     */
    private LocalDateTime usedAt;

    /**
     * 来源
     */
    private String source;

    /**
     * 业务关联 ID（邀请奖励为新用户账号 ID）
     */
    private Long bizRefId;

}
