package com.tonghua.community.module.sysconfig.api.dto;

import com.tonghua.community.module.sysconfig.entity.JobFailLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 任务失败明细新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = JobFailLog.class, reverseConvertGenerate = false)
public class JobFailLogReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "任务名不能为空")
    /**
     * 任务名
     */
    private String jobName;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 错误摘要
     */
    private String errorMsg;

    /**
     * 已重试次数
     */
    private Integer retryCount;

    /**
     * 状态：FAILED/FIXED
     */
    private String status;

    /**
     * 修复时间
     */
    private LocalDateTime fixedAt;

}
