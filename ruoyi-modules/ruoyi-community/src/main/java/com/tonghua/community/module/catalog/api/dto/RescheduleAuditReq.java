package com.tonghua.community.module.catalog.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 调课审核请求。
 *
 * @author tonghua
 */
@Data
public class RescheduleAuditReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 调课申请主键
     */
    @NotNull(message = "申请主键不能为空")
    private Long id;

    /**
     * 是否通过
     */
    @NotNull(message = "审核结论不能为空")
    private Boolean approved;

    /**
     * 审核意见
     */
    private String remark;

}
