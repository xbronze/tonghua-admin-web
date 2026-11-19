package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.GroupbuyOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 团购订单视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = GroupbuyOrder.class)
public class GroupbuyOrderVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
