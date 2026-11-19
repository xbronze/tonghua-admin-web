package com.tonghua.community.module.growth.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 需求采集提交请求。
 *
 * @author tonghua
 */
@Data
public class CollectSubmitCreateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 采集活动，可为空（通用投诉建议）
     */
    private Long activityId;

    /**
     * 提交人
     */
    @NotNull(message = "提交人不能为空")
    private Long accountId;

    /**
     * 提交类型
     */
    @NotBlank(message = "提交类型不能为空")
    private String submitType;

    /**
     * 标题
     */
    @NotBlank(message = "标题不能为空")
    private String title;

    /**
     * 内容
     */
    @NotBlank(message = "内容不能为空")
    private String content;

    /**
     * 图片地址数组（JSON）
     */
    private String images;

}
