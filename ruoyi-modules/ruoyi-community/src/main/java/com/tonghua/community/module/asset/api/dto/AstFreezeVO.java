package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstFreeze;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权益冻结单视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstFreeze.class)
public class AstFreezeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
