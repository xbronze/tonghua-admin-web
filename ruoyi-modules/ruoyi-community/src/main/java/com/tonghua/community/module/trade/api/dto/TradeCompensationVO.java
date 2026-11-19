package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.TradeCompensation;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 交易补偿队列视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = TradeCompensation.class)
public class TradeCompensationVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 业务单号
     */
    private String bizNo;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
