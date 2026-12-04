package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.PaymentRecord;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 支付单视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = PaymentRecord.class)
public class PaymentRecordVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 商户支付单号
     */
    private String outTradeNo;

    /**
     * 订单 ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 付款账号
     */
    private Long accountId;

    /**
     * 付款账号姓名（列表展示用，非持久化）
     */
    private String accountName;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
