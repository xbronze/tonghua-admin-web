package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.CollectSubmit;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 采集提交与回复新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CollectSubmit.class, reverseConvertGenerate = false)
public class CollectSubmitReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 采集活动
     */
    private Long activityId;

    @NotNull(message = "提交人不能为空")
    /**
     * 提交人
     */
    private Long accountId;

    @NotBlank(message = "提交类型不能为空")
    /**
     * 提交类型
     */
    private String submitType;

    @NotBlank(message = "标题不能为空")
    /**
     * 标题
     */
    private String title;

    @NotBlank(message = "内容不能为空")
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

}
