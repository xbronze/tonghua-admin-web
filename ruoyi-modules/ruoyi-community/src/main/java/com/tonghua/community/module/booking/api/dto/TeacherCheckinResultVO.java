package com.tonghua.community.module.booking.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师端核销结果。
 *
 * @author tonghua
 */
@Data
public class TeacherCheckinResultVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 是否核销成功
     */
    private Boolean success;

    /**
     * 结果提示
     */
    private String message;

    /**
     * 上课人姓名
     */
    private String studentName;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 上课时段
     */
    private String timeText;

}
