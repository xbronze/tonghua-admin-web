package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 微信小程序注册请求。
 *
 * <p>openid 由服务端用 code 换取，前端不传，避免伪造。</p>
 *
 * @author tonghua
 */
@Data
public class WxRegisterReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * wx.login 获取的一次性 code
     */
    @NotBlank(message = "微信登录凭证不能为空")
    private String code;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    /**
     * 手机号
     */
    private String phone;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度应为 6-32 个字符")
    /**
     * 密码
     */
    private String password;

    /**
     * 真实姓名
     */
    @Size(max = 32, message = "姓名不能超过 {max} 个字符")
    private String realName;

    @NotNull(message = "请选择所属社区")
    /**
     * 所属社区
     */
    private Long communityId;

    @NotNull(message = "请先确认隐私协议")
    /**
     * 是否确认隐私协议
     */
    private Boolean privacyConfirmed;

    /**
     * 邀请码（邀请人账号 ID，选填）
     */
    private String inviteCode;

}
