package com.tonghua.community.module.account.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 社区变更申请审核请求。
 *
 * @author tonghua
 */
@Data
public class ChangeApplyAuditReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 申请主键
     */
    @NotNull(message = "申请主键不能为空")
    private Long id;

    /**
     * 是否通过
     */
    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    /**
     * 审核意见（驳回必填）
     */
    @Size(max = 255, message = "审核意见不能超过 {max} 个字符")
    private String auditRemark;

}
