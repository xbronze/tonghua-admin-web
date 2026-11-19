package com.tonghua.community.module.trade.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建订单请求。
 *
 * @author tonghua
 */
@Data
public class OrderCreateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 下单账号
     */
    @NotNull(message = "下单账号不能为空")
    private Long accountId;

    /**
     * 社区
     */
    @NotNull(message = "社区不能为空")
    private Long communityId;

    /**
     * 订单类型：SINGLE/CARD/MONTHLY/TERM/RECHARGE/GROUPBUY
     */
    @NotBlank(message = "订单类型不能为空")
    private String orderType;

    /**
     * 业务对象 ID
     */
    private Long bizId;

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
     * 数量
     */
    private Integer qty;

    /**
     * 使用的券
     */
    private Long couponId;

    /**
     * 余额抵扣（分）
     */
    private Long balanceDeduct;

    /**
     * 拼团实例
     */
    private Long groupId;

    /**
     * 幂等键
     */
    private String idemKey;

}
