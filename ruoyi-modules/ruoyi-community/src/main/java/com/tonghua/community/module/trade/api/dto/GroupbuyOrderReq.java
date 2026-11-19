package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.GroupbuyOrder;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 团购订单新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = GroupbuyOrder.class, reverseConvertGenerate = false)
public class GroupbuyOrderReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 单号
     */
    private String orderNo;

    @NotNull(message = "下单账号不能为空")
    /**
     * 下单账号
     */
    private Long accountId;

    @NotNull(message = "活动不能为空")
    /**
     * 活动
     */
    private Long activityId;

    /**
     * 拼团实例
     */
    private Long groupId;

    @NotBlank(message = "模式：GROUP/SINGLE不能为空")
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
