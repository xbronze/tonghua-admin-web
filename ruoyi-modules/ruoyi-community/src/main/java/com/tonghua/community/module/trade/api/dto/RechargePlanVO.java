package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.RechargePlan;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 充值档位视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = RechargePlan.class)
public class RechargePlanVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
