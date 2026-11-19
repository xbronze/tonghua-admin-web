package com.tonghua.community.module.catalog.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 时段/班期课次实体 th_biz_course_session
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_course_session")
public class CourseSession extends ThBaseEntity {

    /**
     * 课程
     */
    private Long courseId;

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
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private Long roomId;

    /**
     * 场地名称
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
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

}
