package com.tonghua.community.module.sysconfig.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作审计日志实体 th_sys_audit_log
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_audit_log")
public class AuditLog extends ThBaseEntity {

    /**
     * 操作人 ID
     */
    private Long operatorId;

    /**
     * 操作人名称
     */
    private String operatorName;

    /**
     * 角色
     */
    private String operatorRole;

    /**
     * 模块
     */
    private String module;

    /**
     * 动作
     */
    private String action;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 变更前快照
     */
    private String beforeValue;

    /**
     * 变更后快照
     */
    private String afterValue;

    /**
     * 原因
     */
    private String reason;

    /**
     * 来源 IP
     */
    private String ip;

    /**
     * 链路 ID
     */
    private String traceId;

}
