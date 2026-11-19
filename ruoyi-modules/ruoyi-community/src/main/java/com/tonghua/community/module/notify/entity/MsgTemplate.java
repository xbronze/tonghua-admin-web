package com.tonghua.community.module.notify.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 消息模板与开关实体 th_msg_template
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_msg_template")
public class MsgTemplate extends ThBaseEntity {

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

}
