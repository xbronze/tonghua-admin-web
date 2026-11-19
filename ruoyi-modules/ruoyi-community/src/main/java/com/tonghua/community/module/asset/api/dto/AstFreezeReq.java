package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstFreeze;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权益冻结单新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstFreeze.class, reverseConvertGenerate = false)
public class AstFreezeReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "权益账户不能为空")
    /**
     * 权益账户
     */
    private Long assetId;

    @NotBlank(message = "业务类型不能为空")
    /**
     * 业务类型
     */
    private String bizType;

    @NotNull(message = "业务 ID不能为空")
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
