package com.tonghua.community.module.notify.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 发送端内消息请求。
 *
 * @author tonghua
 */
@Data
public class MsgSendReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 接收账号
     */
    @NotNull(message = "接收账号不能为空")
    private Long receiverId;

    /**
     * 消息类型：SYSTEM/COLLECT/REPLY
     */
    @NotBlank(message = "消息类型不能为空")
    private String msgType;

    /**
     * 事件编码
     */
    private String eventCode;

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

}
