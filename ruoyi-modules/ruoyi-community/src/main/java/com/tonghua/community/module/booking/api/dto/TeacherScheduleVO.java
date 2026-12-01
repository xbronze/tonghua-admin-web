package com.tonghua.community.module.booking.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师端课表条目。
 *
 * @author tonghua
 */
@Data
public class TeacherScheduleVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 课次主键
     */
    private Long id;

    /**
     * 上课日期（yyyy-MM-dd）
     */
    private String dateText;

    /**
     * 上课时段（HH:mm-HH:mm）
     */
    private String timeText;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 上课地点（场地名称快照）
     */
    private String placeText;

    /**
     * 已约名额
     */
    private Integer booked;

    /**
     * 已到人数（已核销）
     */
    private Integer arrived;

    /**
     * 容量
     */
    private Integer capacity;

    /**
     * 课次状态：OPEN/FULL/FINISHED/CANCELLED
     */
    private String status;

}
