package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 团购活动实体 th_biz_groupbuy_activity
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_groupbuy_activity")
public class GroupbuyActivity extends ThBaseEntity {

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

}
