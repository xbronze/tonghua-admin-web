package com.tonghua.community.module.notify.service;

import com.tonghua.community.module.notify.api.dto.MsgSendReq;

/**
 * 消息业务服务。
 *
 * @author tonghua
 */
public interface NotifyBizService {

    /**
     * 发送端内消息（按去重键幂等）。
     *
     * @param req 发送请求
     * @return 消息主键
     */
    Long send(MsgSendReq req);

    /**
     * 标记消息已读。
     *
     * @param id         消息主键
     * @param receiverId 接收账号
     */
    void markRead(Long id, Long receiverId);

    /**
     * 查询未读消息数。
     *
     * @param receiverId 接收账号
     * @return 未读数量
     */
    long unreadCount(Long receiverId);

    /**
     * 切换消息模板开关。
     *
     * @param id          模板主键
     * @param enabledFlag 开关
     */
    void toggleTemplate(Long id, Integer enabledFlag);

}
