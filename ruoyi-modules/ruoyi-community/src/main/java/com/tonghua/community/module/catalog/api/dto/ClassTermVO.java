package com.tonghua.community.module.catalog.api.dto;

import com.tonghua.community.module.catalog.entity.ClassTerm;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 班期视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = ClassTerm.class)
public class ClassTermVO implements Serializable {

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
     * 社区
     */
    private Long communityId;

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

    /**
     * 开班日期
     */
    private LocalDate startDate;

    /**
     * 结束日期
     */
    private LocalDate endDate;

    /**
     * 上课周次
     */
    private String weekdays;

    /**
     * 开始时刻
     */
    private LocalTime startTime;

    /**
     * 结束时刻
     */
    private LocalTime endTime;

    /**
     * 总课次
     */
    private Integer totalSessions;

    /**
     * 本期招生上限；为空继承课程人数上限
     */
    private Integer capacity;

    /**
     * 已报名数
     */
    private Integer enrolled;

    /**
     * 实际招生上限（班期有值优先，否则取课程人数上限）
     */
    private Integer enrolledLimit;

    /**
     * 课程名称（关联展示）
     */
    private String courseName;

    /**
     * 授课老师（取所属课程，关联展示）
     */
    private String teacherName;

    /**
     * 课程人数上限（取所属课程，关联展示）
     */
    private Integer courseCapacity;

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

    /**
     * 是否公益/免费班期（price 为 null 或 0）。
     * 收费班期走订单购买流程；公益班期直接走课次预约。
     */
    private Boolean isFree;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
