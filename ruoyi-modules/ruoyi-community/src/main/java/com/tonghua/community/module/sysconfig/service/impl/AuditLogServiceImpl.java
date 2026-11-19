package com.tonghua.community.module.sysconfig.service.impl;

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
import com.tonghua.community.module.sysconfig.api.dto.AuditLogReq;
import com.tonghua.community.module.sysconfig.api.dto.AuditLogVO;
import com.tonghua.community.module.sysconfig.entity.AuditLog;
import com.tonghua.community.module.sysconfig.mapper.AuditLogMapper;
import com.tonghua.community.module.sysconfig.service.AuditLogService;

/**
 * 操作审计日志服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogMapper mapper;

    @Override
    public PageResult<AuditLogVO> page(AuditLogReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AuditLog> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getOperatorId() != null, AuditLog::getOperatorId, req.getOperatorId());
        lqw.eq(StringUtils.isNotBlank(req.getModule()), AuditLog::getModule, req.getModule());
        lqw.eq(StringUtils.isNotBlank(req.getAction()), AuditLog::getAction, req.getAction());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), AuditLog::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, AuditLog::getBizId, req.getBizId());
        lqw.like(StringUtils.isNotBlank(req.getTraceId()), AuditLog::getTraceId, req.getTraceId());
        lqw.orderByDesc(AuditLog::getId);
        Page<AuditLogVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AuditLogVO getDetail(Long id) {
        AuditLogVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
