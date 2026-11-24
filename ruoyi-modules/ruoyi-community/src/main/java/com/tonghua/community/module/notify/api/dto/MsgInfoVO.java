package com.tonghua.community.module.notify.api.dto;

import com.tonghua.community.module.notify.entity.MsgInfo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息视图对象（后台管理与居民端共用）。
 *
 * @author tonghua
 */
@Data
@AutoMapper(target = MsgInfo.class)
public class MsgInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;

    /**
     * 信息类型：NOTICE公告/MESSAGE消息
     */
    private String msgType;

    private String title;

    /**
     * 详情（富文本）
     */
    private String content;

    /**
     * 发送范围：ALL/COMMUNITY/USERS
     */
    private String scopeType;

    private Long communityId;

    private Integer importantFlag;

    private Integer topFlag;

    private LocalDateTime sendTime;

    private LocalDateTime publishTime;

    private String status;

    private String bizType;

    private Long bizId;

    private String jumpUrl;

    private LocalDateTime createdAt;

    /**
     * 当前居民是否已读（居民端查询填充）
     */
    private Integer readFlag;

    /**
     * 当前居民阅读时间（居民端查询填充）
     */
    private LocalDateTime readAt;

    /**
     * 指定居民账号ID集合（scope_type=USERS 时后台编辑回显）
     */
    private List<Long> accountIds;

}
