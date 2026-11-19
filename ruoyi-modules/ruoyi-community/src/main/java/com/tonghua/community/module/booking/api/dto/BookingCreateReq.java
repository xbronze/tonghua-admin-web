package com.tonghua.community.module.booking.api.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 提交预约请求。
 *
 * @author tonghua
 */
@Data
public class BookingCreateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号
     */
    @NotNull(message = "账号不能为空")
    private Long accountId;

    /**
     * 时段
     */
    @NotNull(message = "时段不能为空")
    private Long sessionId;

    /**
     * 使用的权益账户
     */
    private Long assetId;

    /**
     * 关联上课人
     */
    private Long relatedId;

    /**
     * 幂等键
     */
    private String idemKey;

}
