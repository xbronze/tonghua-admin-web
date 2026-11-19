package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Distributor;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分销员新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Distributor.class, reverseConvertGenerate = false)
public class DistributorReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "账号不能为空")
    /**
     * 账号
     */
    private Long accountId;

    /**
     * 姓名
     */
    private String realName;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 状态：PENDING/ACTIVE/REJECTED/DISABLED
     */
    private String status;

    /**
     * 申请理由
     */
    private String applyReason;

    /**
     * 审核人
     */
    private Long auditBy;

    /**
     * 审核时间
     */
    private LocalDateTime auditAt;

    /**
     * 审核意见
     */
    private String auditRemark;

    /**
     * 专属海报
     */
    private String posterUrl;

}
