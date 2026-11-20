package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 居民修改密码请求。
 *
 * @author tonghua
 */
@Data
public class ResidentPasswordUpdateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 原密码
     */
    @NotBlank(message = "请输入原密码")
    private String oldPassword;

    /**
     * 新密码（6-32 位）
     */
    @NotBlank(message = "请输入新密码")
    @Size(min = 6, max = 32, message = "密码长度应为 6-32 个字符")
    private String newPassword;

}
