package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstFlow;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权益流水新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstFlow.class, reverseConvertGenerate = false)
public class AstFlowReq implements Serializable {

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

    @NotNull(message = "账号不能为空")
    /**
     * 账号
     */
    private Long accountId;

    @NotBlank(message = "流水类型不能为空")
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

    @NotBlank(message = "幂等键不能为空")
    /**
     * 幂等键
     */
    private String idemKey;

}
