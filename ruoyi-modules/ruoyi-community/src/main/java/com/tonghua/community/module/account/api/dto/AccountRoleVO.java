package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.AccountRole;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 账号角色视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AccountRole.class)
public class AccountRoleVO implements Serializable {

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
     * 角色：STUDENT/TEACHER/DISTRIBUTOR/OPERATOR/ADMIN
     */
    private String roleCode;

    /**
     * 关联业务对象
     */
    private Long bizRefId;

    /**
     * 状态：ACTIVE/DISABLED
     */
    private String status;

    /**
     * 授予时间
     */
    private LocalDateTime grantedAt;

}
