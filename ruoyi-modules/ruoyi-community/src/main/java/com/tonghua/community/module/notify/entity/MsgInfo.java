package com.tonghua.community.module.notify.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.tonghua.community.common.domain.ThBaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 消息主表实体 th_msg_info（公告/消息统一模型）
 *
 * @author tonghua
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("th_msg_info")
public class MsgInfo extends ThBaseEntity {

    /**
     * 信息类型：NOTICE公告/MESSAGE消息
     */
    private String msgType;

    /**
     * 标题
     */
    private String title;

    /**
     * 详情（富文本）
     */
    private String content;

    /**
     * 发送范围：ALL全部居民/COMMUNITY指定社区/USERS指定居民
     */
    private String scopeType;

    /**
     * 社区ID（scope_type=COMMUNITY 时必填）
     */
    private Long communityId;

    /**
     * 是否重要信息
     */
    private Integer importantFlag;

    /**
     * 是否置顶
     */
    private Integer topFlag;

    /**
     * 定时发送时间
     */
    private LocalDateTime sendTime;

    /**
     * 实际发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 状态：DRAFT草稿/PENDING待发布/PUBLISHED已发布/REVOKED已撤回
     */
    private String status;

    /**
     * 业务类型（个人系统消息使用）
     */
    private String bizType;

    /**
     * 业务ID
     */
    private Long bizId;

    /**
     * 跳转地址
     */
    private String jumpUrl;

    /**
     * 个人系统消息去重键
     */
    private String dedupeKey;

}
