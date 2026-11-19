package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstMonthlyUsage;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 月卡日用量视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstMonthlyUsage.class)
public class AstMonthlyUsageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 月卡权益账户
     */
    private Long assetId;

    /**
     * 课程日期
     */
    private LocalDate sessionDate;

    /**
     * 当日已占节数
     */
    private Integer usedQty;

    /**
     * 当日上限
     */
    private Integer limitQty;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
