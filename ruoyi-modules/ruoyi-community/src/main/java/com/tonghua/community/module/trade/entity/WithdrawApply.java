package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 提现申请实体 th_biz_withdraw_apply
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_withdraw_apply")
public class WithdrawApply extends ThBaseEntity {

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

}
