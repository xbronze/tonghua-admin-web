package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 统一订单实体 th_biz_order
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_order")
public class Order extends ThBaseEntity {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 下单账号
     */
    private Long accountId;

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

}
