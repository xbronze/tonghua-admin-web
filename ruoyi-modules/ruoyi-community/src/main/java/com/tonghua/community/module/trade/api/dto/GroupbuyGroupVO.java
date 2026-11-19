package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.GroupbuyGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 拼团实例视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = GroupbuyGroup.class)
public class GroupbuyGroupVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
