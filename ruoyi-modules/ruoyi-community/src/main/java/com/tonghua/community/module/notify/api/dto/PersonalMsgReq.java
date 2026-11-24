package com.tonghua.community.module.notify.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 个人系统消息发送请求（券到期提醒等业务事件使用）。
 *
 * @author tonghua
 */
@Data
public class PersonalMsgReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 接收居民账号ID
     */
    private Long accountId;

    /**
     * 事件编码（与 bizId、accountId 组成去重键）
     */
    private String eventCode;

    private String title;

    private String content;

    private String jumpUrl;

    private String bizType;

    private Long bizId;

}
