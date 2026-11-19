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
import com.tonghua.community.module.booking.api.dto.MakeupApplyReq;
import com.tonghua.community.module.booking.api.dto.MakeupApplyVO;
import com.tonghua.community.module.booking.entity.MakeupApply;
import com.tonghua.community.module.booking.mapper.MakeupApplyMapper;
import com.tonghua.community.module.booking.service.MakeupApplyService;

/**
 * 补核销申请服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class MakeupApplyServiceImpl implements MakeupApplyService {

    private final MakeupApplyMapper mapper;

    @Override
    public PageResult<MakeupApplyVO> page(MakeupApplyReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<MakeupApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getBookingId() != null, MakeupApply::getBookingId, req.getBookingId());
        lqw.eq(req.getTeacherId() != null, MakeupApply::getTeacherId, req.getTeacherId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), MakeupApply::getStatus, req.getStatus());
        lqw.orderByDesc(MakeupApply::getId);
        Page<MakeupApplyVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public MakeupApplyVO getDetail(Long id) {
        MakeupApplyVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
