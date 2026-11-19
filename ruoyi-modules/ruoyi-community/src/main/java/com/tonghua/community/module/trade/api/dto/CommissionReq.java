package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Commission;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 佣金新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Commission.class, reverseConvertGenerate = false)
public class CommissionReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "来源订单不能为空")
    /**
     * 来源订单
     */
    private Long orderId;

    @NotBlank(message = "订单号不能为空")
    /**
     * 订单号
     */
    private String orderNo;

    @NotNull(message = "分销员账号不能为空")
    /**
     * 分销员账号
     */
    private Long distributorId;

    @NotNull(message = "买家不能为空")
    /**
     * 买家
     */
    private Long buyerId;

    /**
     * 佣金基数（分）
     */
    private Long baseAmount;

    /**
     * 比例快照
     */
    private BigDecimal rate;

    @NotNull(message = "佣金金额（分）不能为空")
    /**
     * 佣金金额（分）
     */
    private Long amount;

    /**
     * 状态
     */
    private String status;

    /**
     * 转可提现时间
     */
    private LocalDateTime settleAt;

    /**
     * 失效原因
     */
    private String invalidReason;

}
