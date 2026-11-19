package com.tonghua.community.module.asset.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 权益冻结单实体 th_ast_freeze
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_ast_freeze")
public class AstFreeze extends ThBaseEntity {

    /**
     * 权益账户
     */
    private Long assetId;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 冻结次数
     */
    private Integer qty;

    /**
     * 状态
     */
    private String status;

    /**
     * 结算时间
     */
    private LocalDateTime settledAt;

    /**
     * 释放时间
     */
    private LocalDateTime releasedAt;

}
