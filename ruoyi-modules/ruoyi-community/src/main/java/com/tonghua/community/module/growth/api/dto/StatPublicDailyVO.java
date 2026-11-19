package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.StatPublicDaily;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 公益服务日报视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = StatPublicDaily.class)
public class StatPublicDailyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 统计日期
     */
    private LocalDate statDate;

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 公益场次
     */
    private Integer publicSessionCount;

    /**
     * 服务人次
     */
    private Integer publicPersonCount;

    /**
     * 公益课时（分钟）
     */
    private Integer publicHours;

    /**
     * 反哺金（分）
     */
    private Long feedbackAmount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
