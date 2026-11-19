package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgTemplate;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.io.Serial;
import java.io.Serializable;

/**
 * 消息模板与开关新增/修改/查询请求。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgTemplate.class, reverseConvertGenerate = false)
public class MsgTemplateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键（修改时必填）
     */
    private Long id;

    @NotBlank(message = "事件编码不能为空")
    /**
     * 事件编码
     */
    private String eventCode;

    @NotBlank(message = "模板名称不能为空")
    /**
     * 模板名称
     */
    private String name;

    /**
     * 微信模板 ID
     */
    private String wxTemplateId;

    @NotBlank(message = "端内消息标题不能为空")
    /**
     * 端内消息标题
     */
    private String title;

    @NotBlank(message = "内容模板不能为空")
    /**
     * 内容模板
     */
    private String contentTpl;

    /**
     * 跳转地址模板
     */
    private String jumpUrl;

    @NotBlank(message = "接收角色不能为空")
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

}
