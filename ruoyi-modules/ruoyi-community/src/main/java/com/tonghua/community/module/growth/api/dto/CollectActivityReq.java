package com.tonghua.community.module.growth.api.dto;

import com.tonghua.community.module.growth.entity.CollectActivity;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 需求采集活动新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = CollectActivity.class, reverseConvertGenerate = false)
public class CollectActivityReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    /**
     * 社区
     */
    private Long communityId;

    @NotBlank(message = "标题不能为空")
    /**
     * 标题
     */
    private String title;

    /**
     * 说明
     */
    private String intro;

    @NotBlank(message = "类型：COMPLAINT/SUGGESTION/COURSE/SERVICE/ACTIVITY不能为空")
    /**
     * 类型：COMPLAINT/SUGGESTION/COURSE/SERVICE/ACTIVITY
     */
    private String collectType;

    /**
     * 图片数量上限
     */
    private Integer imageLimit;

    @NotNull(message = "截止时间不能为空")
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

}
