package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 交易补偿队列实体 th_trade_compensation
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_trade_compensation")
public class TradeCompensation extends ThBaseEntity {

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

}
