package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgInfo;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息保存请求（新增/编辑，支持保存草稿或直接发布）。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgInfo.class, reverseConvertGenerate = false)
public class MsgInfoSaveReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（编辑时必填）
     */
    private Long id;

    @NotBlank(message = "信息类型不能为空")
    private String msgType;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200")
    private String title;

    @NotBlank(message = "详情不能为空")
    private String content;

    @NotBlank(message = "发送范围不能为空")
    private String scopeType;

    /**
     * 社区ID（scopeType=COMMUNITY 时必填）
     */
    private Long communityId;

    /**
     * 指定居民账号ID集合（scopeType=USERS 时必填）
     */
    private List<Long> accountIds;

    private Integer importantFlag;

    private Integer topFlag;

    /**
     * 定时发送时间（空为立即发布）
     */
    private LocalDateTime sendTime;

    /**
     * 是否直接发布：false 保存草稿，true 按 sendTime 立即发布或进入待发布
     */
    private Boolean publish;

    private String bizType;

    private Long bizId;

    private String jumpUrl;

}
