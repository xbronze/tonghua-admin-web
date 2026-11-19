package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金实体 th_biz_commission
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_commission")
public class Commission extends ThBaseEntity {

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

}
