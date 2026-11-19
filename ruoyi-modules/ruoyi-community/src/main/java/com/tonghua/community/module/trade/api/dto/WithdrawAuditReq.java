package com.tonghua.community.module.trade.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 提现审核请求。
 *
 * @author tonghua
 */
@Data
public class WithdrawAuditReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 提现申请主键
     */
    @NotNull(message = "提现申请主键不能为空")
    private Long id;

    /**
     * 是否通过
     */
    @NotNull(message = "审核结论不能为空")
    private Boolean approved;

    /**
     * 审核意见
     */
    private String remark;

}
