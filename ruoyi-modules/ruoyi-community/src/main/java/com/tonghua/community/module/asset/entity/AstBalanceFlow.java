package com.tonghua.community.module.asset.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 余额流水实体 th_ast_balance_flow
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_ast_balance_flow")
public class AstBalanceFlow extends ThBaseEntity {

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 流水类型
     */
    private String flowType;

    /**
     * 变动金额（分）
     */
    private Long changeAmount;

    /**
     * 变动前
     */
    private Long beforeAmount;

    /**
     * 变动后
     */
    private Long afterAmount;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 幂等键
     */
    private String idemKey;

}
