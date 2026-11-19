package com.tonghua.community.module.trade.api.dto;

import com.tonghua.community.module.trade.entity.GroupbuyGroup;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 拼团实例新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = GroupbuyGroup.class, reverseConvertGenerate = false)
public class GroupbuyGroupReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 团号
     */
    private String groupNo;

    @NotNull(message = "活动不能为空")
    /**
     * 活动
     */
    private Long activityId;

    @NotNull(message = "团长不能为空")
    /**
     * 团长
     */
    private Long leaderAccountId;

    @NotNull(message = "成团人数不能为空")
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

    @NotNull(message = "成团截止时间不能为空")
    /**
     * 成团截止时间
     */
    private LocalDateTime expireAt;

    /**
     * 成团时间
     */
    private LocalDateTime successAt;

}
