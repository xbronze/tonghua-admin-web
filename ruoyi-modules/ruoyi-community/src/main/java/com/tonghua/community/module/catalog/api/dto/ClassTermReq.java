package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.ClassTerm;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 班期新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = ClassTerm.class, reverseConvertGenerate = false)
public class ClassTermReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "课程不能为空")
    /**
     * 课程
     */
    private Long courseId;

    /**
     * 社区；为空继承课程所属社区
     */
    private Long communityId;

    @NotBlank(message = "班期名称不能为空")
    /**
     * 班期名称
     */
    private String name;

    /**
     * 本期授课老师；为空继承课程老师
     */
    private Long teacherId;

    /**
     * 场地
     */
    private Long roomId;

    /**
     * 场地名称
     */
    private String roomName;

    @NotNull(message = "开班日期不能为空")
    /**
     * 开班日期
     */
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    /**
     * 结束日期
     */
    private LocalDate endDate;

    @NotBlank(message = "上课周次不能为空")
    /**
     * 上课周次
     */
    private String weekdays;

    @NotNull(message = "开始时刻不能为空")
    /**
     * 开始时刻
     */
    private LocalTime startTime;

    @NotNull(message = "结束时刻不能为空")
    /**
     * 结束时刻
     */
    private LocalTime endTime;

    @NotNull(message = "总课次不能为空")
    /**
     * 总课次
     */
    private Integer totalSessions;

    @Min(value = 1, message = "招生上限必须大于 0")
    /**
     * 本期招生上限；为空继承课程人数上限
     */
    private Integer capacity;

    /**
     * 已报名数
     */
    private Integer enrolled;

    /**
     * 整期售价（分）
     */
    private Long price;

    /**
     * 报名截止
     */
    private LocalDateTime enrollDeadline;

    /**
     * 状态：ENROLLING/STARTED/FINISHED/CANCELLED
     */
    private String status;

    /**
     * 取消原因
     */
    private String cancelReason;

}
