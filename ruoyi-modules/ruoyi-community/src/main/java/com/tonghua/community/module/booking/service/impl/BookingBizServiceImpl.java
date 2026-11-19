package com.tonghua.community.module.booking.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.BookingLimit;
import com.tonghua.community.module.account.entity.RelatedPerson;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.BookingLimitMapper;
import com.tonghua.community.module.account.mapper.RelatedPersonMapper;
import com.tonghua.community.module.asset.service.AssetOpsService;
import com.tonghua.community.module.booking.api.dto.BookingCreateReq;
import com.tonghua.community.module.booking.api.dto.BookingVO;
import com.tonghua.community.module.booking.api.dto.CheckinReq;
import com.tonghua.community.module.booking.api.dto.MakeupAuditReq;
import com.tonghua.community.module.booking.api.dto.MakeupSubmitReq;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.entity.CheckinRecord;
import com.tonghua.community.module.booking.entity.MakeupApply;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.booking.mapper.CheckinRecordMapper;
import com.tonghua.community.module.booking.mapper.MakeupApplyMapper;
import com.tonghua.community.module.booking.service.BookingBizService;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import com.tonghua.community.module.sysconfig.entity.ConfigParam;
import com.tonghua.community.module.sysconfig.mapper.ConfigParamMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 预约与核销业务服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class BookingBizServiceImpl implements BookingBizService {

    private static final Set<String> COURSE_BOOKABLE_STATUSES = Set.of("PUBLISHED");
    private static final String SESSION_OPEN = "OPEN";
    private static final String SESSION_FULL = "FULL";
    private static final String BOOKING_BOOKED = "BOOKED";
    private static final String BOOKING_COMPLETED = "COMPLETED";
    private static final String BOOKING_CANCELLED = "CANCELLED";
    private static final String BOOKING_NO_SHOW = "NO_SHOW";
    private static final String APPLY_PENDING = "PENDING";
    private static final String APPLY_APPROVED = "APPROVED";
    private static final String APPLY_REJECTED = "REJECTED";
    private static final String BIZ_BOOKING = "BOOKING";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BookingMapper bookingMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final MakeupApplyMapper makeupApplyMapper;
    private final CourseMapper courseMapper;
    private final CourseSessionMapper sessionMapper;
    private final AccountMapper accountMapper;
    private final BookingLimitMapper bookingLimitMapper;
    private final RelatedPersonMapper relatedPersonMapper;
    private final ConfigParamMapper configParamMapper;
    private final AssetOpsService assetOpsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(BookingCreateReq req) {
        if (StringUtils.isNotBlank(req.getIdemKey())) {
            Booking existing = bookingMapper.selectOne(Wrappers.<Booking>lambdaQuery()
                .eq(Booking::getIdemKey, req.getIdemKey())
                .last("limit 1"));
            if (existing != null) {
                return existing.getId();
            }
        }
        Account account = accountMapper.selectById(req.getAccountId());
        if (account == null) {
            throw ErrorCode.ACCOUNT_NOT_REGISTERED.exception();
        }
        if ("DISABLED".equals(account.getStatus())) {
            throw ErrorCode.ACCOUNT_DISABLED.exception();
        }
        BookingLimit limit = bookingLimitMapper.selectOne(Wrappers.<BookingLimit>lambdaQuery()
            .eq(BookingLimit::getAccountId, req.getAccountId())
            .eq(BookingLimit::getStatus, "ACTIVE")
            .gt(BookingLimit::getEndAt, LocalDateTime.now())
            .last("limit 1"));
        if (limit != null) {
            throw ErrorCode.BOOKING_LIMITED.exception(TIME_FORMATTER.format(limit.getEndAt()));
        }
        CourseSession session = sessionMapper.selectById(req.getSessionId());
        if (session == null || (!SESSION_OPEN.equals(session.getStatus()) && !SESSION_FULL.equals(session.getStatus()))) {
            throw ErrorCode.SESSION_NOT_BOOKABLE.exception();
        }
        if (session.getSessionDate().isBefore(LocalDate.now())) {
            throw ErrorCode.SESSION_NOT_BOOKABLE.exception();
        }
        Course course = courseMapper.selectById(session.getCourseId());
        if (course == null || !COURSE_BOOKABLE_STATUSES.contains(course.getStatus())) {
            throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
        }
        Long duplicate = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getAccountId, req.getAccountId())
            .eq(Booking::getSessionId, req.getSessionId())
            .eq(Booking::getStatus, BOOKING_BOOKED));
        if (duplicate != null && duplicate > 0) {
            throw ErrorCode.BOOKING_DUPLICATE.exception();
        }
        Long active = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getAccountId, req.getAccountId())
            .eq(Booking::getStatus, BOOKING_BOOKED));
        int maxActive = getIntParam("booking.max_active", 3);
        if (active != null && active >= maxActive) {
            throw ErrorCode.ACTIVE_BOOKING_LIMIT.exception(maxActive);
        }
        RelatedPerson related = null;
        if (req.getRelatedId() != null) {
            related = relatedPersonMapper.selectById(req.getRelatedId());
            if (related == null || !req.getAccountId().equals(related.getAccountId())) {
                throw ErrorCode.RELATED_PERSON_NOT_OWNED.exception();
            }
        }
        int rows = sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
            .setSql("booked = booked + 1, status = IF(booked >= capacity, 'FULL', status)")
            .eq(CourseSession::getId, session.getId())
            .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL)
            .apply("booked < capacity"));
        if (rows == 0) {
            throw ErrorCode.SESSION_SEAT_TAKEN.exception();
        }
        boolean free = course.getPrice() == null || course.getPrice() <= 0;
        Booking booking = new Booking();
        booking.setBookingNo(generateNo("BK"));
        booking.setAccountId(req.getAccountId());
        booking.setSessionId(session.getId());
        booking.setCourseId(session.getCourseId());
        booking.setTermId(session.getTermId());
        booking.setSource(session.getTermId() == null ? "DROP_IN" : "TERM");
        booking.setFreeFlag(free ? 1 : 0);
        booking.setRelatedId(req.getRelatedId());
        if (related != null) {
            booking.setRelatedName(related.getName());
            booking.setRelatedType(related.getType());
        }
        booking.setStatus(BOOKING_BOOKED);
        booking.setIdemKey(req.getIdemKey());
        booking.setSessionDate(session.getSessionDate());
        try {
            bookingMapper.insert(booking);
        } catch (DuplicateKeyException e) {
            throw ErrorCode.BOOKING_DUPLICATE.exception();
        }
        if (!free) {
            if (req.getAssetId() == null) {
                throw ErrorCode.ASSET_INSUFFICIENT.exception();
            }
            Long freezeId = assetOpsService.freeze(req.getAssetId(), BIZ_BOOKING, booking.getId());
            bookingMapper.update(null, Wrappers.<Booking>lambdaUpdate()
                .set(Booking::getAssetId, req.getAssetId())
                .set(Booking::getFreezeId, freezeId)
                .eq(Booking::getId, booking.getId()));
        }
        return booking.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long id, Long accountId, String cancelType) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        if (accountId != null && !accountId.equals(booking.getAccountId())) {
            throw ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        if (!BOOKING_BOOKED.equals(booking.getStatus())) {
            throw ErrorCode.BOOKING_STATE_NOT_ALLOWED.exception();
        }
        CourseSession session = sessionMapper.selectById(booking.getSessionId());
        if (session != null && session.getSessionDate() != null && session.getStartTime() != null) {
            LocalDateTime start = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
            if (LocalDateTime.now().isAfter(start.minusHours(2))) {
                throw ErrorCode.CANCEL_TOO_LATE.exception();
            }
        }
        doCancel(booking, StringUtils.isBlank(cancelType) ? "STUDENT" : cancelType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminCancel(Long id, String reason) {
        Booking booking = bookingMapper.selectById(id);
        if (booking == null) {
            throw ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        if (!BOOKING_BOOKED.equals(booking.getStatus()) && !BOOKING_NO_SHOW.equals(booking.getStatus())) {
            throw ErrorCode.BOOKING_STATE_NOT_ALLOWED.exception();
        }
        doCancel(booking, "OPERATOR");
    }

    @Override
    public PageResult<BookingVO> pageMy(Long accountId, String status, PageQuery pageQuery) {
        Page<BookingVO> page = bookingMapper.selectVoPage(pageQuery.build(), Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getAccountId, accountId)
            .eq(StringUtils.isNotBlank(status), Booking::getStatus, status)
            .orderByDesc(Booking::getId));
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<BookingVO> listSessionBookings(Long sessionId) {
        return bookingMapper.selectVoList(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getSessionId, sessionId)
            .orderByAsc(Booking::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long checkin(CheckinReq req) {
        Booking booking = bookingMapper.selectById(req.getBookingId());
        if (booking == null) {
            throw ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        CheckinRecord existing = checkinRecordMapper.selectOne(Wrappers.<CheckinRecord>lambdaQuery()
            .eq(CheckinRecord::getBizType, BIZ_BOOKING)
            .eq(CheckinRecord::getBizId, booking.getId())
            .last("limit 1"));
        if (existing != null) {
            throw ErrorCode.ALREADY_CHECKED_IN.exception(TIME_FORMATTER.format(existing.getCheckinAt()));
        }
        if (!BOOKING_BOOKED.equals(booking.getStatus()) && !BOOKING_NO_SHOW.equals(booking.getStatus())) {
            throw ErrorCode.BOOKING_STATE_NOT_ALLOWED.exception();
        }
        CourseSession session = sessionMapper.selectById(booking.getSessionId());
        boolean proxy = req.getProxyFlag() != null && req.getProxyFlag() == 1;
        if (!proxy && session != null && session.getSessionDate() != null && session.getStartTime() != null) {
            LocalDateTime start = LocalDateTime.of(session.getSessionDate(), session.getStartTime());
            LocalDateTime end = LocalDateTime.of(session.getSessionDate(), session.getEndTime());
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(start.minusMinutes(30)) || now.isAfter(end.plusHours(2))) {
                throw ErrorCode.CHECKIN_TOO_EARLY.exception();
            }
        }
        CheckinRecord record = new CheckinRecord();
        record.setBizType(BIZ_BOOKING);
        record.setBizId(booking.getId());
        record.setBookingId(booking.getId());
        record.setSessionId(booking.getSessionId());
        record.setAccountId(booking.getAccountId());
        record.setRelatedId(booking.getRelatedId());
        record.setRelatedName(booking.getRelatedName());
        record.setOperatorId(req.getOperatorId());
        record.setOperatorRole(req.getOperatorRole());
        record.setCheckinType(req.getCheckinType());
        record.setCheckinAt(LocalDateTime.now());
        record.setProxyFlag(proxy ? 1 : 0);
        record.setProxyReason(req.getProxyReason());
        try {
            checkinRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw ErrorCode.ALREADY_CHECKED_IN.exception(TIME_FORMATTER.format(LocalDateTime.now()));
        }
        bookingMapper.update(null, Wrappers.<Booking>lambdaUpdate()
            .set(Booking::getStatus, BOOKING_COMPLETED)
            .set(Booking::getCheckinAt, record.getCheckinAt())
            .eq(Booking::getId, booking.getId()));
        if (booking.getFreezeId() != null) {
            assetOpsService.settle(booking.getFreezeId());
        }
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitMakeup(MakeupSubmitReq req) {
        Booking booking = bookingMapper.selectById(req.getBookingId());
        if (booking == null) {
            throw ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        if (BOOKING_COMPLETED.equals(booking.getStatus())) {
            throw ErrorCode.ALREADY_CHECKED_IN.exception(TIME_FORMATTER.format(booking.getCheckinAt()));
        }
        CourseSession session = sessionMapper.selectById(booking.getSessionId());
        if (session != null && session.getSessionDate() != null && session.getEndTime() != null) {
            LocalDateTime end = LocalDateTime.of(session.getSessionDate(), session.getEndTime());
            LocalDateTime now = LocalDateTime.now();
            if (now.isBefore(end)) {
                throw ErrorCode.CHECKIN_TOO_EARLY.exception();
            }
            if (now.isAfter(end.plusHours(48))) {
                throw ErrorCode.MAKEUP_TOO_LATE.exception();
            }
        }
        Long pending = makeupApplyMapper.selectCount(Wrappers.<MakeupApply>lambdaQuery()
            .eq(MakeupApply::getBookingId, req.getBookingId())
            .eq(MakeupApply::getStatus, APPLY_PENDING));
        if (pending != null && pending > 0) {
            throw ErrorCode.REPEAT_SUBMIT.exception();
        }
        MakeupApply apply = new MakeupApply();
        apply.setBookingId(req.getBookingId());
        apply.setTeacherId(req.getTeacherId());
        apply.setReason(req.getReason());
        apply.setStatus(APPLY_PENDING);
        makeupApplyMapper.insert(apply);
        return apply.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditMakeup(MakeupAuditReq req, Long auditorId) {
        MakeupApply apply = makeupApplyMapper.selectById(req.getId());
        if (apply == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!APPLY_PENDING.equals(apply.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        if (approved) {
            CheckinReq checkin = new CheckinReq();
            checkin.setBookingId(apply.getBookingId());
            checkin.setOperatorId(auditorId);
            checkin.setOperatorRole("OPERATOR");
            checkin.setCheckinType("MANUAL");
            checkin.setProxyFlag(1);
            checkin.setProxyReason("补核销审核通过");
            checkin(checkin);
        }
        makeupApplyMapper.update(null, Wrappers.<MakeupApply>lambdaUpdate()
            .set(MakeupApply::getStatus, approved ? APPLY_APPROVED : APPLY_REJECTED)
            .set(MakeupApply::getAuditBy, auditorId)
            .set(MakeupApply::getAuditAt, LocalDateTime.now())
            .set(MakeupApply::getAuditRemark, req.getRemark())
            .eq(MakeupApply::getId, apply.getId()));
    }

    /**
     * 执行取消（释放名额与冻结）。
     *
     * @param booking    预约
     * @param cancelType 取消方
     */
    private void doCancel(Booking booking, String cancelType) {
        bookingMapper.update(null, Wrappers.<Booking>lambdaUpdate()
            .set(Booking::getStatus, BOOKING_CANCELLED)
            .set(Booking::getCancelAt, LocalDateTime.now())
            .set(Booking::getCancelType, cancelType)
            .eq(Booking::getId, booking.getId()));
        sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
            .setSql("booked = GREATEST(booked - 1, 0), status = IF(status = 'FULL', 'OPEN', status)")
            .eq(CourseSession::getId, booking.getSessionId()));
        if (booking.getFreezeId() != null) {
            assetOpsService.release(booking.getFreezeId());
        }
    }

    /**
     * 读取整型业务参数。
     *
     * @param key          参数键
     * @param defaultValue 默认值
     * @return 参数值
     */
    private int getIntParam(String key, int defaultValue) {
        ConfigParam param = configParamMapper.selectOne(Wrappers.<ConfigParam>lambdaQuery()
            .eq(ConfigParam::getParamKey, key)
            .last("limit 1"));
        if (param == null || StringUtils.isBlank(param.getParamValue())) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(param.getParamValue().trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 生成业务单号。
     *
     * @param prefix 前缀
     * @return 单号
     */
    private String generateNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
            + ThreadLocalRandom.current().nextInt(1000, 10000);
    }

}
