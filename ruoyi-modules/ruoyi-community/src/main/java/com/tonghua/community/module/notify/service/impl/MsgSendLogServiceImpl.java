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
import com.tonghua.community.module.notify.api.dto.MsgSendLogReq;
import com.tonghua.community.module.notify.api.dto.MsgSendLogVO;
import com.tonghua.community.module.notify.entity.MsgSendLog;
import com.tonghua.community.module.notify.mapper.MsgSendLogMapper;
import com.tonghua.community.module.notify.service.MsgSendLogService;

/**
 * 订阅消息发送日志服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class MsgSendLogServiceImpl implements MsgSendLogService {

    private final MsgSendLogMapper mapper;

    @Override
    public PageResult<MsgSendLogVO> page(MsgSendLogReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<MsgSendLog> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getReceiverId() != null, MsgSendLog::getReceiverId, req.getReceiverId());
        lqw.eq(StringUtils.isNotBlank(req.getEventCode()), MsgSendLog::getEventCode, req.getEventCode());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), MsgSendLog::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getMsgKey()), MsgSendLog::getMsgKey, req.getMsgKey());
        lqw.orderByDesc(MsgSendLog::getId);
        Page<MsgSendLogVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public MsgSendLogVO getDetail(Long id) {
        MsgSendLogVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
