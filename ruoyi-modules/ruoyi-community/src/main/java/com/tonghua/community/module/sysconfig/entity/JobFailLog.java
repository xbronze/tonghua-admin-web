package com.tonghua.community.module.sysconfig.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 任务失败明细实体 th_sys_job_fail_log
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_job_fail_log")
public class JobFailLog extends ThBaseEntity {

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
