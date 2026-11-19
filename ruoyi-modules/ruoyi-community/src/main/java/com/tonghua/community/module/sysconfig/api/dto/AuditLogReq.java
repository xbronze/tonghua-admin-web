package com.tonghua.community.module.sysconfig.api.dto;

import com.tonghua.community.module.sysconfig.entity.AuditLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 操作审计日志新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AuditLog.class, reverseConvertGenerate = false)
public class AuditLogReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "操作人 ID不能为空")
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

    @NotBlank(message = "模块不能为空")
    /**
     * 模块
     */
    private String module;

    @NotBlank(message = "动作不能为空")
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
