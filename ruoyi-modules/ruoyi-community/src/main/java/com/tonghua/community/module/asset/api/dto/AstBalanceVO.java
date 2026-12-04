package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstBalance;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 账户余额视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstBalance.class)
public class AstBalanceVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 账号姓名（列表展示用，非持久化）
     */
    private String accountName;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
