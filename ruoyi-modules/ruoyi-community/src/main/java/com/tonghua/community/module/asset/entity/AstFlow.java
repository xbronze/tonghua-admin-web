package com.tonghua.community.module.asset.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 权益流水实体 th_ast_flow
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_ast_flow")
public class AstFlow extends ThBaseEntity {

    /**
     * 权益账户
     */
    private Long assetId;

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 流水类型
     */
    private String flowType;

    /**
     * 可用次数净变动
     */
    private Integer changeQty;

    /**
     * 变动前
     */
    private Integer beforeQty;

    /**
     * 变动后
     */
    private Integer afterQty;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 反向流水
     */
    private Long reverseOf;

    /**
     * 操作人
     */
    private Long operatorId;

    /**
     * 原因
     */
    private String reason;

    /**
     * 幂等键
     */
    private String idemKey;

}
