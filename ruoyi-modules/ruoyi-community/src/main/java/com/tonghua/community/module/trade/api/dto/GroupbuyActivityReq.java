package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.GroupbuyActivity;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 团购活动新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = GroupbuyActivity.class, reverseConvertGenerate = false)
public class GroupbuyActivityReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "社区不能为空")
    /**
     * 社区
     */
    private Long communityId;

    @NotBlank(message = "商品名称不能为空")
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

    @NotBlank(message = "模式：GROUP/SINGLE/BOTH不能为空")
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

    @NotBlank(message = "自提点地址不能为空")
    /**
     * 自提点地址
     */
    private String pickupPoint;

    @NotNull(message = "自提社区不能为空")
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
