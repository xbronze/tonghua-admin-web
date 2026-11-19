package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import com.tonghua.community.module.account.entity.BookingLimit;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 限制约课设置请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = BookingLimit.class, reverseConvertGenerate = false)
public class BookingLimitReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 账号
     */
    @NotNull(message = "账号不能为空")
    private Long accountId;

    /**
     * 限制原因
     */
    @NotBlank(message = "限制原因不能为空")
    @Size(max = 255, message = "限制原因不能超过 {max} 个字符")
    private String reason;

    /**
     * 触发时的爽约次数
     */
    @Min(value = 0, message = "爽约次数不能小于 0")
    private Integer noshowCount;

    /**
     * 生效时间
     */
    @NotNull(message = "生效时间不能为空")
    private LocalDateTime startAt;

    /**
     * 解除时间
     */
    @NotNull(message = "解除时间不能为空")
    private LocalDateTime endAt;

}
