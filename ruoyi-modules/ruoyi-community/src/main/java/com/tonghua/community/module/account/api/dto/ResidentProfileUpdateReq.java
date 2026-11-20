package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 居民个人信息修改请求。
 *
 * <p>所属社区注册后不可自行更改，因此不在此请求中开放。</p>
 *
 * @author tonghua
 */
@Data
public class ResidentProfileUpdateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 真实姓名
     */
    @NotBlank(message = "姓名不能为空")
    @Size(max = 32, message = "姓名不能超过 {max} 个字符")
    private String realName;

}
