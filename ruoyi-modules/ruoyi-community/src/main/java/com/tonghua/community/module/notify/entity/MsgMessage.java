package com.tonghua.community.module.notify.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 端内消息实体 th_msg_message
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_msg_message")
public class MsgMessage extends ThBaseEntity {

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

}
