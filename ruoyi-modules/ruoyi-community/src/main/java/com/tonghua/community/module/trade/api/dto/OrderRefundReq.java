package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.OrderRefund;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 退款单新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = OrderRefund.class, reverseConvertGenerate = false)
public class OrderRefundReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 退款单号
     */
    private String refundNo;

    @NotNull(message = "订单 ID不能为空")
    /**
     * 订单 ID
     */
    private Long orderId;

    @NotBlank(message = "订单号不能为空")
    /**
     * 订单号
     */
    private String orderNo;

    @NotNull(message = "账号不能为空")
    /**
     * 账号
     */
    private Long accountId;

    @NotNull(message = "退款金额（分）不能为空")
    /**
     * 退款金额（分）
     */
    private Long refundAmount;

    @NotBlank(message = "退款原因不能为空")
    /**
     * 退款原因
     */
    private String reason;

    /**
     * 操作人
     */
    private Long operatorId;

    /**
     * 状态
     */
    private String status;

    /**
     * 微信退款单号
     */
    private String wxRefundId;

    /**
     * 退款完成时间
     */
    private LocalDateTime refundedAt;

}
