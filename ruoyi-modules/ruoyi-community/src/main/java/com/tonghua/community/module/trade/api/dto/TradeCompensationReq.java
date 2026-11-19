package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.TradeCompensation;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 交易补偿队列新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = TradeCompensation.class, reverseConvertGenerate = false)
public class TradeCompensationReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "业务单号不能为空")
    /**
     * 业务单号
     */
    private String bizNo;

    @NotBlank(message = "补偿类型不能为空")
    /**
     * 补偿类型
     */
    private String type;

    /**
     * 补偿参数
     */
    private String payload;

    /**
     * 状态
     */
    private String status;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 最近错误
     */
    private String lastError;

    /**
     * 最近重试时间
     */
    private LocalDateTime lastRetryAt;

}
