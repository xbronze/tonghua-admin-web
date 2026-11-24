package com.tonghua.community.module.trade.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 发券请求。
 *
 * @author tonghua
 */
@Data
public class CouponIssueReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 券模板
     */
    @NotNull(message = "券模板不能为空")
    private Long templateId;

    /**
     * 接收账号
     */
    @NotNull(message = "接收账号不能为空")
    private Long accountId;

    /**
     * 来源：RECHARGE/ISSUE/ACTIVITY/CLAIM/REGISTER/INVITE
     */
    private String source;

    /**
     * 业务关联 ID（邀请奖励为新用户账号 ID）
     */
    private Long bizRefId;

}
