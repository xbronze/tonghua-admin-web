package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.CouponTemplate;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 券模板新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CouponTemplate.class, reverseConvertGenerate = false)
public class CouponTemplateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "券名称不能为空")
    /**
     * 券名称
     */
    private String name;

    @NotBlank(message = "类型：FULL_CUT/DISCOUNT/GIFT不能为空")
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

}
