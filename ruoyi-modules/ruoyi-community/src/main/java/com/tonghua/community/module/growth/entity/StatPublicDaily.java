package com.tonghua.community.module.growth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 公益服务日报实体 th_biz_stat_public_daily
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_stat_public_daily")
public class StatPublicDaily extends ThBaseEntity {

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

}
