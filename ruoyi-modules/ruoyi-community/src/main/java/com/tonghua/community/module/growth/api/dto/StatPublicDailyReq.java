package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.StatPublicDaily;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 公益服务日报新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = StatPublicDaily.class, reverseConvertGenerate = false)
public class StatPublicDailyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "统计日期不能为空")
    /**
     * 统计日期
     */
    private LocalDate statDate;

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 公益场次
     */
    private Integer publicSessionCount;

    /**
     * 服务人次
     */
    private Integer publicPersonCount;

    /**
     * 公益课时（分钟）
     */
    private Integer publicHours;

    /**
     * 反哺金（分）
     */
    private Long feedbackAmount;

}
