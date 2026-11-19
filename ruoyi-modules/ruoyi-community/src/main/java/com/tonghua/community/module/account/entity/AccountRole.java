package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 账号角色实体 th_sys_account_role
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_account_role")
public class AccountRole extends ThBaseEntity {

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 角色：STUDENT/TEACHER/DISTRIBUTOR/OPERATOR/ADMIN
     */
    private String roleCode;

    /**
     * 关联业务对象（TEACHER 时存 th_sys_teacher.id）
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
