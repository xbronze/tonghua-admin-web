package com.tonghua.community.module.booking.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师端历史授课条目。
 *
 * @author tonghua
 */
@Data
public class TeacherHistoryVO implements Serializable {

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
     * 到课人数（已核销）
     */
    private Long attended;

    /**
     * 缺勤人数（爽约 + 缺勤）
     */
    private Long absent;

}
