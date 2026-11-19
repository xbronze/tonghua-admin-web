package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.WithdrawApply;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 提现申请视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = WithdrawApply.class)
public class WithdrawApplyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 申请单号
     */
    private String applyNo;

    /**
     * 分销员账号
     */
    private Long distributorId;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
