package com.tonghua.community.module.sysconfig.api.dto;

import com.tonghua.community.module.sysconfig.entity.AuditLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 操作审计日志视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AuditLog.class)
public class AuditLogVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
