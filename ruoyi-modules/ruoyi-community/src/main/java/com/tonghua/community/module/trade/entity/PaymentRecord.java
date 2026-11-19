package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 支付单实体 th_biz_payment_record
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_payment_record")
public class PaymentRecord extends ThBaseEntity {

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
