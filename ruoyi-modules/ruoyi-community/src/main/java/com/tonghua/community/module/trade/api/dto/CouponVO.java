package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Coupon;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户券视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Coupon.class)
public class CouponVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 券码
     */
    private String couponNo;

    /**
     * 模板 ID
     */
    private Long templateId;

    /**
     * 券模板名称（关联展示）
     */
    private String templateName;

    /**
     * 适用范围（关联模板）：ALL/COURSE/GROUPBUY/RECHARGE
     */
    private String applyScope;

    /**
     * 赠品说明（关联模板）
     */
    private String giftDesc;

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
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
