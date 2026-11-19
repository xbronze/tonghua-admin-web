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
import com.tonghua.community.module.notify.api.dto.MsgTemplateReq;
import com.tonghua.community.module.notify.api.dto.MsgTemplateVO;
import com.tonghua.community.module.notify.entity.MsgTemplate;
import com.tonghua.community.module.notify.mapper.MsgTemplateMapper;
import com.tonghua.community.module.notify.service.MsgTemplateService;

/**
 * 消息模板与开关服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class MsgTemplateServiceImpl implements MsgTemplateService {

    private final MsgTemplateMapper mapper;

    @Override
    public PageResult<MsgTemplateVO> page(MsgTemplateReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<MsgTemplate> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(req.getEventCode()), MsgTemplate::getEventCode, req.getEventCode());
        lqw.eq(StringUtils.isNotBlank(req.getReceiverRole()), MsgTemplate::getReceiverRole, req.getReceiverRole());
        lqw.eq(StringUtils.isNotBlank(req.getChannel()), MsgTemplate::getChannel, req.getChannel());
        lqw.eq(StringUtils.isNotBlank(req.getAuditStatus()), MsgTemplate::getAuditStatus, req.getAuditStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), MsgTemplate::getName, req.getName());
        lqw.orderByDesc(MsgTemplate::getId);
        Page<MsgTemplateVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public MsgTemplateVO getDetail(Long id) {
        MsgTemplateVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(MsgTemplateReq req) {
        MsgTemplate entity = MapstructUtils.convert(req, MsgTemplate.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(MsgTemplateReq req) {
        MsgTemplate existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        MsgTemplate entity = MapstructUtils.convert(req, MsgTemplate.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MsgTemplate existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        mapper.deleteById(id);
    }

}
