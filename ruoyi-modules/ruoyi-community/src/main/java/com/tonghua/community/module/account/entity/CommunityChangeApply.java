package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 社区变更申请实体 th_sys_community_change_apply
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_community_change_apply")
public class CommunityChangeApply extends ThBaseEntity {

    /**
     * 申请人账号
     */
    private Long accountId;

    /**
     * 当前社区
     */
    private Long fromCommunityId;

    /**
     * 目标社区
     */
    private Long toCommunityId;

    /**
     * 申请理由
     */
    private String reason;

    /**
     * 状态：PENDING/APPROVED/REJECTED
     */
    private String status;

    /**
     * 审核人
     */
    private Long auditBy;

    /**
     * 审核时间
     */
    private LocalDateTime auditAt;

    /**
     * 审核意见（驳回必填）
     */
    private String auditRemark;

}
