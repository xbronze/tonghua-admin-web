package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.CouponTemplate;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 券模板视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CouponTemplate.class)
public class CouponTemplateVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
