package com.tonghua.community.module.asset.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 月卡日用量实体 th_ast_monthly_usage
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_ast_monthly_usage")
public class AstMonthlyUsage extends ThBaseEntity {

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

}
