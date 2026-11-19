package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 账号状态变更请求。
 *
 * @author tonghua
 */
@Data
public class AccountStatusReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号主键
     */
    @NotNull(message = "账号主键不能为空")
    private Long id;

    /**
     * 状态：ENABLED/DISABLED
     */
    @NotBlank(message = "状态不能为空")
    private String status;

    /**
     * 备注
     */
    @Size(max = 255, message = "备注不能超过 {max} 个字符")
    private String remark;

}
