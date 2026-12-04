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
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.booking.api.dto.BookingReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.booking.service.BookingService;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 预约服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingMapper mapper;
    private final AccountMapper accountMapper;
    private final CourseMapper courseMapper;
    private final CourseSessionMapper sessionMapper;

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
        fillDisplay(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public BookingVO getDetail(Long id) {
        BookingVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillDisplay(List.of(vo));
        return vo;
    }

    /**
     * 填充列表展示字段：账号姓名、课程名称、课次起止时间。
     *
     * @param records 预约列表
     */
    private void fillDisplay(List<BookingVO> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> accountIds = records.stream()
            .map(BookingVO::getAccountId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> courseIds = records.stream()
            .map(BookingVO::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> sessionIds = records.stream()
            .map(BookingVO::getSessionId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Account> accountMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Function.identity(), (a, b) -> a));
        Map<Long, Course> courseMap = courseIds.isEmpty() ? Map.of()
            : courseMapper.selectByIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, Function.identity(), (a, b) -> a));
        Map<Long, CourseSession> sessionMap = sessionIds.isEmpty() ? Map.of()
            : sessionMapper.selectByIds(sessionIds).stream()
                .collect(Collectors.toMap(CourseSession::getId, Function.identity(), (a, b) -> a));
        for (BookingVO vo : records) {
            Account account = accountMap.get(vo.getAccountId());
            if (account != null) {
                vo.setAccountName(account.getRealName());
            }
            Course course = courseMap.get(vo.getCourseId());
            if (course != null) {
                vo.setCourseName(course.getName());
            }
            CourseSession session = sessionMap.get(vo.getSessionId());
            if (session != null) {
                vo.setSessionStartTime(session.getStartTime());
                vo.setSessionEndTime(session.getEndTime());
            }
        }
    }

}
