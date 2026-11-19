package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.GroupbuyActivity;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 团购活动视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = GroupbuyActivity.class)
public class GroupbuyActivityVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 封面
     */
    private String coverUrl;

    /**
     * 详情
     */
    private String detail;

    /**
     * 模式：GROUP/SINGLE/BOTH
     */
    private String mode;

    /**
     * 拼团价（分）
     */
    private Long groupPrice;

    /**
     * 单品价（分）
     */
    private Long singlePrice;

    /**
     * 成团人数
     */
    private Integer groupSize;

    /**
     * 成团时限
     */
    private Integer deadlineHours;

    /**
     * 自提点地址
     */
    private String pickupPoint;

    /**
     * 自提社区
     */
    private Long pickupCommunityId;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 锁定库存
     */
    private Integer lockedStock;

    /**
     * 已售
     */
    private Integer sold;

    /**
     * 是否允许用券
     */
    private Integer couponFlag;

    /**
     * 是否允许余额抵扣
     */
    private Integer balanceFlag;

    /**
     * 状态
     */
    private String status;

    /**
     * 开始时间
     */
    private LocalDateTime startAt;

    /**
     * 结束时间
     */
    private LocalDateTime endAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
