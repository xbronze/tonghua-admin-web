package com.tonghua.community.module.booking.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 老师端课次预约名单。
 *
 * @author tonghua
 */
@Data
public class TeacherRosterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 课次信息
     */
    private TeacherScheduleVO session;

    /**
     * 学员名单
     */
    private List<TeacherRosterStudentVO> students;

}
