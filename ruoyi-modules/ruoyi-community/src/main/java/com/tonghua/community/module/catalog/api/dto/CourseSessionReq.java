package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.CourseSession;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 时段/班期课次新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CourseSession.class, reverseConvertGenerate = false)
public class CourseSessionReq implements Serializable {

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
     * 班期 ID
     */
    private Long termId;

    /**
     * 社区（由所属课程带出，前端无需传）
     */
    private Long communityId;

    /**
     * 场地
     */
    private Long roomId;

    /**
     * 场地名称
     */
    private String roomName;

    @NotNull(message = "上课日期不能为空")
    /**
     * 上课日期
     */
    private LocalDate sessionDate;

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

    @NotNull(message = "容量不能为空")
    /**
     * 容量
     */
    private Integer capacity;

    /**
     * 已占名额
     */
    private Integer booked;

    /**
     * 状态：OPEN/FULL/CANCELLED/FINISHED
     */
    private String status;

    /**
     * 班期内课次序号
     */
    private Integer seqNo;

    /**
     * 取消原因
     */
    private String cancelReason;

}
