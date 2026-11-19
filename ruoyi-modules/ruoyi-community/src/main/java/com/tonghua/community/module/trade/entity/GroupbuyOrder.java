package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 团购订单实体 th_biz_groupbuy_order
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_groupbuy_order")
public class GroupbuyOrder extends ThBaseEntity {

    /**
     * 单号
     */
    private String orderNo;

    /**
     * 下单账号
     */
    private Long accountId;

    /**
     * 活动
     */
    private Long activityId;

    /**
     * 拼团实例
     */
    private Long groupId;

    /**
     * 模式：GROUP/SINGLE
     */
    private String mode;

    /**
     * 数量
     */
    private Integer qty;

    /**
     * 商品金额（分）
     */
    private Long goodsAmount;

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
     * 自提点快照
     */
    private String pickupPoint;

    /**
     * 状态
     */
    private String status;

    /**
     * 自提核销时间
     */
    private LocalDateTime pickupAt;

}
