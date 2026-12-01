package com.tonghua.community.module.booking.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师端预约名单学员条目。
 *
 * @author tonghua
 */
@Data
public class TeacherRosterStudentVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预约主键
     */
    private Long bookingId;

    /**
     * 上课人姓名（关联上课人优先，否则取账号本人姓名）
     */
    private String studentName;

    /**
     * 预约账号姓名（关联人）
     */
    private String relatedName;

    /**
     * 使用权益类型文案：次卡/通兑月卡/单次票/免费
     */
    private String assetTypeText;

    /**
     * 预约状态：BOOKED/COMPLETED/NO_SHOW/ABSENT
     */
    private String status;

    /**
     * 核销时间（HH:mm，未核销为空）
     */
    private String checkinTimeText;

}
