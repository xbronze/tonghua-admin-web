package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.CollectActivity;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 需求采集活动视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CollectActivity.class)
public class CollectActivityVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 社区
     */
    private Long communityId;

    /**
     * 标题
     */
    private String title;

    /**
     * 说明
     */
    private String intro;

    /**
     * 类型：COMPLAINT/SUGGESTION/COURSE/SERVICE/ACTIVITY
     */
    private String collectType;

    /**
     * 图片数量上限
     */
    private Integer imageLimit;

    /**
     * 截止时间
     */
    private LocalDateTime deadline;

    /**
     * 状态：ONGOING/CLOSED
     */
    private String status;

    /**
     * 发布人
     */
    private Long publishedBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
