package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Coupon;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户券新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Coupon.class, reverseConvertGenerate = false)
public class CouponReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 券码
     */
    private String couponNo;

    @NotNull(message = "模板 ID不能为空")
    /**
     * 模板 ID
     */
    private Long templateId;

    @NotNull(message = "持有账号不能为空")
    /**
     * 持有账号
     */
    private Long accountId;

    @NotBlank(message = "类型不能为空")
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

}
