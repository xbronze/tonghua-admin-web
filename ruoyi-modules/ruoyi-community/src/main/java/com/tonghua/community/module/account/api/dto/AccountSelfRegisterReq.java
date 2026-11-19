package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 小程序居民自助注册请求。
 *
 * @author tonghua
 */
@Data
public class AccountSelfRegisterReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 微信 openid（必填，唯一）
     */
    @NotBlank(message = "openid 不能为空")
    @Size(max = 64, message = "openid 长度不能超过 {max}")
    private String openid;

    /**
     * 微信 unionid
     */
    @Size(max = 64, message = "unionid 长度不能超过 {max}")
    private String unionid;

    /**
     * 真实姓名
     */
    @Size(max = 32, message = "姓名不能超过 {max} 个字符")
    private String realName;

    /**
     * 手机号（账号唯一标识）
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 密码（6-32 位）
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度应为 6-32 个字符")
    private String password;

    /**
     * 所属社区（必填，注册后不可自行更改）
     */
    @NotNull(message = "请选择所属社区")
    private Long communityId;

    /**
     * 是否确认隐私协议
     */
    @NotNull(message = "请先确认隐私协议")
    private Boolean privacyConfirmed;

}
