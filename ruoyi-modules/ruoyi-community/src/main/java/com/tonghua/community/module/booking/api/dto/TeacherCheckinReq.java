package com.tonghua.community.module.booking.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 老师端核销请求。
 *
 * @author tonghua
 */
@Data
public class TeacherCheckinReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预约主键（手动核销时必填）
     */
    private Long bookingId;

    /**
     * 核销码（数字码核销时必填）
     */
    private String code;

}
