package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.WithdrawApply;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 提现申请新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = WithdrawApply.class, reverseConvertGenerate = false)
public class WithdrawApplyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 申请单号
     */
    private String applyNo;

    @NotNull(message = "分销员账号不能为空")
    /**
     * 分销员账号
     */
    private Long distributorId;

    @NotNull(message = "申请金额（分）不能为空")
    /**
     * 申请金额（分）
     */
    private Long amount;

    /**
     * 状态
     */
    private String status;

    /**
     * 收款方式备注
     */
    private String channelRemark;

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
     * 打款完成时间
     */
    private LocalDateTime paidAt;

}
