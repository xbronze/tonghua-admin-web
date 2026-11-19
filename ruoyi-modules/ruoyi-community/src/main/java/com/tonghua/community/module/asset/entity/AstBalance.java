package com.tonghua.community.module.asset.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 账户余额实体 th_ast_balance
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_ast_balance")
public class AstBalance extends ThBaseEntity {

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 可用余额（分）
     */
    private Long balance;

    /**
     * 累计充值（分）
     */
    private Long totalRecharge;

    /**
     * 累计消费（分）
     */
    private Long totalConsume;

    /**
     * 乐观锁版本
     */
    private Integer version;

}
