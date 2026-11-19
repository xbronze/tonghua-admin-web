package com.tonghua.community.module.asset.api.dto;

import com.tonghua.community.module.asset.entity.AstMonthlyUsage;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 月卡日用量新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = AstMonthlyUsage.class, reverseConvertGenerate = false)
public class AstMonthlyUsageReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "月卡权益账户不能为空")
    /**
     * 月卡权益账户
     */
    private Long assetId;

    @NotNull(message = "课程日期不能为空")
    /**
     * 课程日期
     */
    private LocalDate sessionDate;

    /**
     * 当日已占节数
     */
    private Integer usedQty;

    @NotNull(message = "当日上限不能为空")
    /**
     * 当日上限
     */
    private Integer limitQty;

}
