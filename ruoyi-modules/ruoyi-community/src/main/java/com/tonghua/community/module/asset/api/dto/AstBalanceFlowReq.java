package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstBalanceFlow;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 余额流水新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstBalanceFlow.class, reverseConvertGenerate = false)
public class AstBalanceFlowReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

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

    @NotBlank(message = "幂等键不能为空")
    /**
     * 幂等键
     */
    private String idemKey;

}
