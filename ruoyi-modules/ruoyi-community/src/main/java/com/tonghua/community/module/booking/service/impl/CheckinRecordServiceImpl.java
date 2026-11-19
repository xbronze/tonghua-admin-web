package com.tonghua.community.module.booking.service.impl;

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
import com.tonghua.community.module.booking.api.dto.CheckinRecordReq;
import com.tonghua.community.module.booking.api.dto.CheckinRecordVO;
import com.tonghua.community.module.booking.entity.CheckinRecord;
import com.tonghua.community.module.booking.mapper.CheckinRecordMapper;
import com.tonghua.community.module.booking.service.CheckinRecordService;

/**
 * 核销记录服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CheckinRecordServiceImpl implements CheckinRecordService {

    private final CheckinRecordMapper mapper;

    @Override
    public PageResult<CheckinRecordVO> page(CheckinRecordReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<CheckinRecord> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), CheckinRecord::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, CheckinRecord::getBizId, req.getBizId());
        lqw.eq(req.getBookingId() != null, CheckinRecord::getBookingId, req.getBookingId());
        lqw.eq(req.getSessionId() != null, CheckinRecord::getSessionId, req.getSessionId());
        lqw.eq(req.getAccountId() != null, CheckinRecord::getAccountId, req.getAccountId());
        lqw.eq(req.getOperatorId() != null, CheckinRecord::getOperatorId, req.getOperatorId());
        lqw.orderByDesc(CheckinRecord::getId);
        Page<CheckinRecordVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CheckinRecordVO getDetail(Long id) {
        CheckinRecordVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
