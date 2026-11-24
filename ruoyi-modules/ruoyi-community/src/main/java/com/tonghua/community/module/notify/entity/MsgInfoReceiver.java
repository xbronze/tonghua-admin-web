package com.tonghua.community.module.notify.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息接收记录实体 th_msg_info_receiver
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_msg_info_receiver")
public class MsgInfoReceiver extends ThBaseEntity {

    /**
     * 消息ID
     */
    private Long messageId;

    /**
     * 接收居民账号ID
     */
    private Long accountId;

    /**
     * 是否已读：0未读 1已读
     */
    private Integer readFlag;

    /**
     * 阅读时间
     */
    private LocalDateTime readAt;

}
