package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 限制约课申诉审核请求。
 *
 * @author tonghua
 */
@Data
public class AppealAuditReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 申诉主键
     */
    @NotNull(message = "申诉主键不能为空")
    private Long id;

    /**
     * 是否通过
     */
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    /**
     * 审核意见
     */
    @Size(max = 255, message = "审核意见不能超过 {max} 个字符")
    private String auditRemark;

}
