package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstBalance;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 账户余额新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstBalance.class, reverseConvertGenerate = false)
public class AstBalanceReq implements Serializable {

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
