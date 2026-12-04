package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Order;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 统一订单视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Order.class)
public class OrderVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 下单账号
     */
    private Long accountId;

    /**
     * 账号姓名（列表展示用，非持久化）
     */
    private String accountName;

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 类型
     */
    private String orderType;

    /**
     * 业务对象 ID
     */
    private Long bizId;

    /**
     * 商品/班期/档位名称（列表展示用，非持久化）
     */
    private String productName;

    /**
     * 商品信息快照
     */
    private String bizSnapshot;

    /**
     * 班期 ID
     */
    private Long termId;

    /**
     * 报名关联上课人
     */
    private Long relatedId;

    /**
     * 关联人姓名
     */
    private String relatedName;

    /**
     * 拼团实例 ID
     */
    private Long groupId;

    /**
     * 数量
     */
    private Integer qty;

    /**
     * 商品金额（分）
     */
    private Long goodsAmount;

    /**
     * 使用的券
     */
    private Long couponId;

    /**
     * 券抵扣（分）
     */
    private Long couponDiscount;

    /**
     * 余额抵扣（分）
     */
    private Long balanceDeduct;

    /**
     * 实付（分）
     */
    private Long payAmount;

    /**
     * 运费（分）
     */
    private Long freightAmount;

    /**
     * 佣金比例快照
     */
    private BigDecimal commissionRate;

    /**
     * 状态
     */
    private String status;

    /**
     * 支付时间
     */
    private LocalDateTime paidAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 关闭时间
     */
    private LocalDateTime closedAt;

    /**
     * 关闭原因
     */
    private String closeReason;

    /**
     * 幂等键
     */
    private String idemKey;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
