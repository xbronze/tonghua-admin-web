package com.tonghua.community.module.catalog.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 班期实体 th_biz_class_term
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_class_term")
public class ClassTerm extends ThBaseEntity {

    /**
     * 课程
     */
    private Long courseId;

    /**
     * 社区；为空继承课程所属社区
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long communityId;

    /**
     * 班期名称
     */
    private String name;

    /**
     * 本期授课老师；为空继承课程老师
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long teacherId;

    /**
     * 场地
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long roomId;

    /**
     * 场地名称
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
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
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Integer capacity;

    /**
     * 已报名数（上限为本期招生上限）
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
