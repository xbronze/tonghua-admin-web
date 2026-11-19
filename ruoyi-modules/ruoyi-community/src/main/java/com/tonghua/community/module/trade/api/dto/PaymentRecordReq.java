package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.PaymentRecord;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 支付单新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = PaymentRecord.class, reverseConvertGenerate = false)
public class PaymentRecordReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "商户支付单号不能为空")
    /**
     * 商户支付单号
     */
    private String outTradeNo;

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

    @NotNull(message = "付款账号不能为空")
    /**
     * 付款账号
     */
    private Long accountId;

    @NotNull(message = "支付金额（分）不能为空")
    /**
     * 支付金额（分）
     */
    private Long amount;

    /**
     * 支付渠道
     */
    private String channel;

    /**
     * 微信支付单号
     */
    private String transactionId;

    /**
     * 状态
     */
    private String status;

    /**
     * 支付成功时间
     */
    private LocalDateTime paidAt;

    /**
     * 回调原文
     */
    private String notifyBody;

}
