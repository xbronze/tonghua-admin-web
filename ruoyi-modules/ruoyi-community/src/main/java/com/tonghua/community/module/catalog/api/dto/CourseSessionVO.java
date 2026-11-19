package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.CourseSession;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 时段/班期课次视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CourseSession.class)
public class CourseSessionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 课程
     */
    private Long courseId;

    /**
     * 课程名称（关联展示）
     */
    private String courseName;

    /**
     * 班期 ID
     */
    private Long termId;

    /**
     * 社区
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

    /**
     * 上课日期
     */
    private LocalDate sessionDate;

    /**
     * 开始时刻
     */
    private LocalTime startTime;

    /**
     * 结束时刻
     */
    private LocalTime endTime;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
