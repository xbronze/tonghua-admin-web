package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 社区变更申请提交请求。
 *
 * @author tonghua
 */
@Data
public class ChangeApplyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 申请人账号（待微信登录接入后由登录上下文获取）
     */
    /**
     * 账号（由登录态注入，前端无需传入）
     */
    private Long accountId;

    /**
     * 目标社区
     */
    @NotNull(message = "目标社区不能为空")
    private Long toCommunityId;

    /**
     * 申请理由
     */
    @NotBlank(message = "申请理由不能为空")
    @Size(max = 255, message = "申请理由不能超过 {max} 个字符")
    private String reason;

}
