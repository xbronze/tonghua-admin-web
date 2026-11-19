package com.tonghua.community.module.notify.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 订阅消息发送日志实体 th_msg_send_log
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_msg_send_log")
public class MsgSendLog extends ThBaseEntity {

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

}
