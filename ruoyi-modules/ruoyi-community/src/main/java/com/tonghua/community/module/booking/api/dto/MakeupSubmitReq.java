package com.tonghua.community.module.booking.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 补核销申请请求。
 *
 * @author tonghua
 */
@Data
public class MakeupSubmitReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 预约
     */
    @NotNull(message = "预约不能为空")
    private Long bookingId;

    /**
     * 申请老师
     */
    @NotNull(message = "申请老师不能为空")
    private Long teacherId;

    /**
     * 补核销原因
     */
    @NotBlank(message = "补核销原因不能为空")
    private String reason;

}
