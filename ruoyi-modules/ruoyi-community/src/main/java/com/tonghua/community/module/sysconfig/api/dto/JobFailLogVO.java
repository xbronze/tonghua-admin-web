package com.tonghua.community.module.sysconfig.api.dto;

import com.tonghua.community.module.sysconfig.entity.JobFailLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 任务失败明细视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = JobFailLog.class)
public class JobFailLogVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
