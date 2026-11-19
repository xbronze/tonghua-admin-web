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
import com.tonghua.community.module.booking.api.dto.BookingReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.booking.service.BookingService;

/**
 * 预约服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingMapper mapper;

    @Override
    public PageResult<BookingVO> page(BookingReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Booking> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, Booking::getAccountId, req.getAccountId());
        lqw.eq(req.getSessionId() != null, Booking::getSessionId, req.getSessionId());
        lqw.eq(req.getCourseId() != null, Booking::getCourseId, req.getCourseId());
        lqw.eq(req.getTermId() != null, Booking::getTermId, req.getTermId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Booking::getStatus, req.getStatus());
        lqw.eq(req.getSessionDate() != null, Booking::getSessionDate, req.getSessionDate());
        lqw.like(StringUtils.isNotBlank(req.getBookingNo()), Booking::getBookingNo, req.getBookingNo());
        lqw.orderByDesc(Booking::getId);
        Page<BookingVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public BookingVO getDetail(Long id) {
        BookingVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
