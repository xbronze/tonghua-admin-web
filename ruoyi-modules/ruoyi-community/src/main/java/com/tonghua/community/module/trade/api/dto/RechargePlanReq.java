package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.RechargePlan;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 充值档位新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = RechargePlan.class, reverseConvertGenerate = false)
public class RechargePlanReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "档位名称不能为空")
    /**
     * 档位名称
     */
    private String name;

    @NotNull(message = "实付金额（分）不能为空")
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
