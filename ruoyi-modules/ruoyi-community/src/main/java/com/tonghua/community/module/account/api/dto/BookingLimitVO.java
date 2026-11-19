package com.tonghua.community.module.account.api.dto;

import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import com.tonghua.community.module.account.entity.BookingLimit;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 限制约课记录视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = BookingLimit.class)
public class BookingLimitVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 账号
     */
    private Long accountId;

    /**
     * 账号昵称
     */
    private String accountNickname;

    /**
     * 限制原因
     */
    private String reason;

    /**
     * 触发时的爽约次数
     */
    private Integer noshowCount;

    /**
     * 生效时间
     */
    private LocalDateTime startAt;

    /**
     * 解除时间
     */
    private LocalDateTime endAt;

    /**
     * 状态：ACTIVE/RELEASED/REVOKED
     */
    private String status;

    /**
     * 设置人
     */
    private Long operatorId;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

}
