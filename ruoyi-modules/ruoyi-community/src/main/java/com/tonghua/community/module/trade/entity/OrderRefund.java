package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 退款单实体 th_biz_order_refund
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_order_refund")
public class OrderRefund extends ThBaseEntity {

    /**
     * 退款单号
     */
    private String refundNo;

    /**
     * 订单 ID
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 退款金额（分）
     */
    private Long refundAmount;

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
