package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.Distributor;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分销员视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Distributor.class)
public class DistributorVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
