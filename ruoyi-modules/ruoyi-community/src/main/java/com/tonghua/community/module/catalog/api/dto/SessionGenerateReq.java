package com.tonghua.community.module.catalog.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 批量排课请求。
 *
 * @author tonghua
 */
@Data
public class SessionGenerateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 课程
     */
    @NotNull(message = "课程不能为空")
    private Long courseId;

    /**
     * 班期（散课为空）
     */
    private Long termId;

    /**
     * 开始日期
     */
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    /**
     * 结束日期
     */
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    /**
     * 上课周次，如 3 或 2,4（周一为 1）
     */
    @NotBlank(message = "上课周次不能为空")
    private String weekdays;

    /**
     * 开始时刻
     */
    @NotNull(message = "开始时刻不能为空")
    private LocalTime startTime;

    /**
     * 结束时刻
     */
    @NotNull(message = "结束时刻不能为空")
    private LocalTime endTime;

    /**
     * 容量
     */
    @NotNull(message = "容量不能为空")
    private Integer capacity;

    /**
     * 场地
     */
    private Long roomId;

    /**
     * 场地名称
     */
    private String roomName;

    /**
     * 课次序号起始值（班期排课使用）
     */
    private Integer seqStart;

}
