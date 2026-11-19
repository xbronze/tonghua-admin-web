package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgMessage;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 端内消息新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgMessage.class, reverseConvertGenerate = false)
public class MsgMessageReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotNull(message = "接收账号不能为空")
    /**
     * 接收账号
     */
    private Long receiverId;

    @NotBlank(message = "消息类型不能为空")
    /**
     * 消息类型
     */
    private String msgType;

    /**
     * 事件编码
     */
    private String eventCode;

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
     * 跳转地址
     */
    private String jumpUrl;

    /**
     * 业务类型
     */
    private String bizType;

    /**
     * 业务 ID
     */
    private Long bizId;

    /**
     * 是否已读
     */
    private Integer readFlag;

    /**
     * 阅读时间
     */
    private LocalDateTime readAt;

    @NotBlank(message = "去重键不能为空")
    /**
     * 去重键
     */
    private String dedupeKey;

}
