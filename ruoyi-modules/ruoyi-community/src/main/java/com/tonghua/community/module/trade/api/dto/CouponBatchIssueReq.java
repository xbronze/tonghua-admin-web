package com.tonghua.community.module.trade.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 批量发券请求。
 *
 * <p>发放对象三选一：指定账号列表、指定社区内启用账号、全部启用账号。</p>
 *
 * @author tonghua
 */
@Data
public class CouponBatchIssueReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 券模板
     */
    @NotNull(message = "券模板不能为空")
    private Long templateId;

    /**
     * 指定接收账号（可多选）
     */
    private List<Long> accountIds;

    /**
     * 按社区发放：社区内全部启用账号
     */
    private Long communityId;

    /**
     * 是否发放给全部启用账号
     */
    private Boolean allUsers;

    /**
     * 来源：RECHARGE/ISSUE/ACTIVITY/REGISTER
     */
    private String source;

}
