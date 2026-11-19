package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.CollectSubmit;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 采集提交与回复视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CollectSubmit.class)
public class CollectSubmitVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 采集活动
     */
    private Long activityId;

    /**
     * 提交人
     */
    private Long accountId;

    /**
     * 提交类型
     */
    private String submitType;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片地址数组
     */
    private String images;

    /**
     * 状态
     */
    private String status;

    /**
     * 回复内容
     */
    private String replyContent;

    /**
     * 回复人
     */
    private Long replyBy;

    /**
     * 回复时间
     */
    private LocalDateTime replyAt;

    /**
     * 采纳后关联课程
     */
    private Long adoptCourseId;

    /**
     * 开课通知是否已发
     */
    private Integer notifiedFlag;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
