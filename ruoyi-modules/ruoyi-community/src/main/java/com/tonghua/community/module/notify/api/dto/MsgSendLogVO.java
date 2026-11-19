package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgSendLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 订阅消息发送日志视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgSendLog.class)
public class MsgSendLogVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 唯一键
     */
    private String msgKey;

    /**
     * 接收账号
     */
    private Long receiverId;

    /**
     * openid
     */
    private String openid;

    /**
     * 事件
     */
    private String eventCode;

    /**
     * 模板
     */
    private String wxTemplateId;

    /**
     * 发送参数
     */
    private String payload;

    /**
     * 状态：SUCCESS/FAIL/SKIP
     */
    private String status;

    /**
     * 失败原因
     */
    private String failReason;

    /**
     * 重试次数
     */
    private Integer retryCount;

    /**
     * 发送时间
     */
    private LocalDateTime sentAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
