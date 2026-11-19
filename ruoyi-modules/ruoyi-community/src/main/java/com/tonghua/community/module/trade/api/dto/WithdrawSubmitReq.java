package com.tonghua.community.module.trade.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 提现申请请求。
 *
 * @author tonghua
 */
@Data
public class WithdrawSubmitReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 分销员账号
     */
    @NotNull(message = "分销员账号不能为空")
    private Long distributorId;

    /**
     * 申请金额（分）
     */
    @NotNull(message = "申请金额不能为空")
    private Long amount;

    /**
     * 收款方式备注
     */
    private String channelRemark;

}
