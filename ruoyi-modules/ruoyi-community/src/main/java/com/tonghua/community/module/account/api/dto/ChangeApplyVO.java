package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.CommunityChangeApply;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 社区变更申请视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CommunityChangeApply.class)
public class ChangeApplyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 申请人账号
     */
    private Long accountId;

    /**
     * 申请人昵称
     */
    private String accountNickname;

    /**
     * 当前社区
     */
    private Long fromCommunityId;

    /**
     * 当前社区名称
     */
    private String fromCommunityName;

    /**
     * 目标社区
     */
    private Long toCommunityId;

    /**
     * 目标社区名称
     */
    private String toCommunityName;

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
     * 审核意见
     */
    private String auditRemark;

    /**
     * 申请时间
     */
    private LocalDateTime createdAt;

}
