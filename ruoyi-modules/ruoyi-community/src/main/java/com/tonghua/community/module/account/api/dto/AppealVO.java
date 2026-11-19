package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.Appeal;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 限制约课申诉视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = Appeal.class)
public class AppealVO implements Serializable {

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
     * 账号昵称
     */
    private String accountNickname;

    /**
     * 关联限制记录
     */
    private Long limitId;

    /**
     * 申诉理由
     */
    private String reason;

    /**
     * 图片地址数组
     */
    private List<String> images;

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
     * 提交时间
     */
    private LocalDateTime createdAt;

}
