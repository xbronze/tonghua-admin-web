package com.tonghua.community.module.notify.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.notify.api.dto.MsgMessageReq;
import com.tonghua.community.module.notify.api.dto.MsgMessageVO;
import com.tonghua.community.module.notify.entity.MsgMessage;
import com.tonghua.community.module.notify.mapper.MsgMessageMapper;
import com.tonghua.community.module.notify.service.MsgMessageService;

/**
 * 端内消息服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class MsgMessageServiceImpl implements MsgMessageService {

    private final MsgMessageMapper mapper;

    @Override
    public PageResult<MsgMessageVO> page(MsgMessageReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<MsgMessage> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getReceiverId() != null, MsgMessage::getReceiverId, req.getReceiverId());
        lqw.eq(StringUtils.isNotBlank(req.getMsgType()), MsgMessage::getMsgType, req.getMsgType());
        lqw.eq(StringUtils.isNotBlank(req.getEventCode()), MsgMessage::getEventCode, req.getEventCode());
        lqw.eq(req.getReadFlag() != null, MsgMessage::getReadFlag, req.getReadFlag());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), MsgMessage::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, MsgMessage::getBizId, req.getBizId());
        lqw.orderByDesc(MsgMessage::getId);
        Page<MsgMessageVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public MsgMessageVO getDetail(Long id) {
        MsgMessageVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
