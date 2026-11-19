package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.OrderRefund;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 退款单视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = OrderRefund.class)
public class OrderRefundVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
