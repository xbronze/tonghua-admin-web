package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 微信小程序登录请求（wx.login 返回的 code）。
 *
 * @author tonghua
 */
@Data
public class WxLoginReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * wx.login 获取的一次性 code
     */
    @NotBlank(message = "微信登录凭证不能为空")
    private String code;

}
