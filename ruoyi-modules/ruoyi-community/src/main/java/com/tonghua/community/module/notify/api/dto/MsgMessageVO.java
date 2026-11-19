package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgMessage;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 端内消息视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgMessage.class)
public class MsgMessageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 接收账号
     */
    private Long receiverId;

    /**
     * 消息类型
     */
    private String msgType;

    /**
     * 事件编码
     */
    private String eventCode;

    /**
     * 标题
     */
    private String title;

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

    /**
     * 去重键
     */
    private String dedupeKey;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
