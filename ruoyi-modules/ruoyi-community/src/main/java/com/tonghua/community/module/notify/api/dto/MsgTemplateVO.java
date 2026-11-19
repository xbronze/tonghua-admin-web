package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgTemplate;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.time.LocalDateTime;

import java.io.Serial;
import java.io.Serializable;

/**
 * 消息模板与开关视图对象。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgTemplate.class)
public class MsgTemplateVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 事件编码
     */
    private String eventCode;

    /**
     * 模板名称
     */
    private String name;

    /**
     * 微信模板 ID
     */
    private String wxTemplateId;

    /**
     * 端内消息标题
     */
    private String title;

    /**
     * 内容模板
     */
    private String contentTpl;

    /**
     * 跳转地址模板
     */
    private String jumpUrl;

    /**
     * 接收角色
     */
    private String receiverRole;

    /**
     * 渠道：IN_APP/SUBSCRIBE/BOTH
     */
    private String channel;

    /**
     * 开关
     */
    private Integer enabledFlag;

    /**
     * 审核状态：APPROVED/PENDING
     */
    private String auditStatus;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
