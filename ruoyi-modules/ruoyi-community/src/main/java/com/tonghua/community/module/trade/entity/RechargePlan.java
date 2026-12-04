package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 充值档位实体 th_biz_recharge_plan
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_recharge_plan")
public class RechargePlan extends ThBaseEntity {

    /**
     * 档位名称
     */
    private String name;

    /**
     * 实付金额（分）
     */
    private Long payAmount;

    /**
     * 赠送金额（分）
     */
    private Long giftBalance;

    /**
     * 赠送券模板 ID（逗号分隔）
     */
    private String giftCouponIds;

    /**
     * 状态：ENABLED/DISABLED
     */
    private String status;

    /**
     * 排序
     */
    private Integer sortNo;

}
