package com.tonghua.community.module.trade.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 退款申请请求。
 *
 * @author tonghua
 */
@Data
public class OrderRefundApplyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 订单
     */
    @NotNull(message = "订单不能为空")
    private Long orderId;

    /**
     * 账号
     */
    /**
     * 账号（由登录态注入，前端无需传入）
     */
    private Long accountId;

    /**
     * 退款原因
     */
    @NotBlank(message = "退款原因不能为空")
    private String reason;

}
