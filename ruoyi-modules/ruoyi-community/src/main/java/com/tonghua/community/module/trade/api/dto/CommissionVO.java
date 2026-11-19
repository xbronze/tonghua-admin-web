package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Commission;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 佣金视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Commission.class)
public class CommissionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 来源订单
     */
    private Long orderId;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分销员账号
     */
    private Long distributorId;

    /**
     * 买家
     */
    private Long buyerId;

    /**
     * 佣金基数（分）
     */
    private Long baseAmount;

    /**
     * 比例快照
     */
    private BigDecimal rate;

    /**
     * 佣金金额（分）
     */
    private Long amount;

    /**
     * 状态
     */
    private String status;

    /**
     * 转可提现时间
     */
    private LocalDateTime settleAt;

    /**
     * 失效原因
     */
    private String invalidReason;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
