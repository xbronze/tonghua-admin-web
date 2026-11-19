package com.tonghua.community.module.account.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 限制约课记录实体 th_sys_booking_limit
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_sys_booking_limit")
public class BookingLimit extends ThBaseEntity {

    /**
     * 账号
     */
    private Long accountId;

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
     * 设置人（系统触发为空）
     */
    private Long operatorId;

}
