package com.tonghua.community.module.growth.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 需求采集回复请求。
 *
 * @author tonghua
 */
@Data
public class CollectReplyReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 提交记录主键
     */
    @NotNull(message = "提交记录主键不能为空")
    private Long id;

    /**
     * 回复内容
     */
    @NotBlank(message = "回复内容不能为空")
    private String replyContent;

    /**
     * 回复人
     */
    private Long replyBy;

    /**
     * 采纳后关联课程
     */
    private Long adoptCourseId;

}
