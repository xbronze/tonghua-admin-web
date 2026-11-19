package com.tonghua.community.module.trade.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 拼团实例实体 th_biz_groupbuy_group
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_biz_groupbuy_group")
public class GroupbuyGroup extends ThBaseEntity {

    /**
     * 团号
     */
    private String groupNo;

    /**
     * 活动
     */
    private Long activityId;

    /**
     * 团长
     */
    private Long leaderAccountId;

    /**
     * 成团人数
     */
    private Integer requiredSize;

    /**
     * 已参团人数
     */
    private Integer joinedSize;

    /**
     * 状态
     */
    private String status;

    /**
     * 成团截止时间
     */
    private LocalDateTime expireAt;

    /**
     * 成团时间
     */
    private LocalDateTime successAt;

}
