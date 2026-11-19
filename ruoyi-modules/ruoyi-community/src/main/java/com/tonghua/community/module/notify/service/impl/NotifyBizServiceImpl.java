package com.tonghua.community.module.notify.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.notify.api.dto.MsgSendReq;
import com.tonghua.community.module.notify.entity.MsgMessage;
import com.tonghua.community.module.notify.entity.MsgTemplate;
import com.tonghua.community.module.notify.mapper.MsgMessageMapper;
import com.tonghua.community.module.notify.mapper.MsgTemplateMapper;
import com.tonghua.community.module.notify.service.NotifyBizService;

import java.time.LocalDateTime;

/**
 * 消息业务服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class NotifyBizServiceImpl implements NotifyBizService {

    private final MsgMessageMapper messageMapper;
    private final MsgTemplateMapper templateMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long send(MsgSendReq req) {
        String event = StringUtils.isBlank(req.getEventCode()) ? req.getMsgType() : req.getEventCode();
        String dedupeKey = event + ":" + (req.getBizId() == null ? "0" : req.getBizId()) + ":" + req.getReceiverId();
        MsgMessage existing = messageMapper.selectOne(Wrappers.<MsgMessage>lambdaQuery()
            .eq(MsgMessage::getDedupeKey, dedupeKey)
            .last("limit 1"));
        if (existing != null) {
            return existing.getId();
        }
        MsgMessage message = new MsgMessage();
        message.setReceiverId(req.getReceiverId());
        message.setMsgType(req.getMsgType());
        message.setEventCode(req.getEventCode());
        message.setTitle(req.getTitle());
        message.setContent(req.getContent());
        message.setJumpUrl(req.getJumpUrl());
        message.setBizType(req.getBizType());
        message.setBizId(req.getBizId());
        message.setReadFlag(0);
        message.setDedupeKey(dedupeKey);
        messageMapper.insert(message);
        return message.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long id, Long receiverId) {
        MsgMessage message = messageMapper.selectById(id);
        if (message == null || !message.getReceiverId().equals(receiverId)) {
            throw ErrorCode.MSG_NOT_FOUND.exception();
        }
        messageMapper.update(null, Wrappers.<MsgMessage>lambdaUpdate()
            .set(MsgMessage::getReadFlag, 1)
            .set(MsgMessage::getReadAt, LocalDateTime.now())
            .eq(MsgMessage::getId, id));
    }

    @Override
    public long unreadCount(Long receiverId) {
        Long count = messageMapper.selectCount(Wrappers.<MsgMessage>lambdaQuery()
            .eq(MsgMessage::getReceiverId, receiverId)
            .eq(MsgMessage::getReadFlag, 0));
        return count == null ? 0L : count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTemplate(Long id, Integer enabledFlag) {
        MsgTemplate template = templateMapper.selectById(id);
        if (template == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        templateMapper.update(null, Wrappers.<MsgTemplate>lambdaUpdate()
            .set(MsgTemplate::getEnabledFlag, enabledFlag == null || enabledFlag == 0 ? 0 : 1)
            .eq(MsgTemplate::getId, id));
    }

}
