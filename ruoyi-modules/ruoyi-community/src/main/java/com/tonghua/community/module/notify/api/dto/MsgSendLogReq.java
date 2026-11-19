package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgSendLog;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 订阅消息发送日志新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgSendLog.class, reverseConvertGenerate = false)
public class MsgSendLogReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "唯一键不能为空")
    /**
     * 唯一键
     */
    private String msgKey;

    @NotNull(message = "接收账号不能为空")
    /**
     * 接收账号
     */
    private Long receiverId;

    /**
     * openid
     */
    private String openid;

    @NotBlank(message = "事件不能为空")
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
