package com.tonghua.community.module.booking.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.MapstructUtils;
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
import com.tonghua.community.module.asset.api.dto.AstAccountVO;
import com.tonghua.community.module.asset.entity.AstAccount;
import com.tonghua.community.module.asset.entity.AstMonthlyUsage;
import com.tonghua.community.module.asset.mapper.AstAccountMapper;
import com.tonghua.community.module.asset.mapper.AstMonthlyUsageMapper;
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
import com.tonghua.community.module.catalog.service.CourseService;
import com.tonghua.community.module.sysconfig.entity.ConfigParam;
import com.tonghua.community.module.sysconfig.mapper.ConfigParamMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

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
    private static final String SESSION_FINISHED = "FINISHED";
    private static final String BOOKING_BOOKED = "BOOKED";
    private static final String BOOKING_COMPLETED = "COMPLETED";
    private static final String BOOKING_CANCELLED = "CANCELLED";
    private static final String BOOKING_NO_SHOW = "NO_SHOW";
    private static final String APPLY_PENDING = "PENDING";
    private static final String APPLY_APPROVED = "APPROVED";
    private static final String APPLY_REJECTED = "REJECTED";
    private static final String BIZ_BOOKING = "BOOKING";
    private static final String ASSET_ACTIVE = "ACTIVE";
    private static final String ASSET_MONTHLY = "MONTHLY";
    private static final String ASSET_CARD = "CARD";
    private static final String ASSET_SINGLE = "SINGLE";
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
    private final AstAccountMapper assetAccountMapper;
    private final AstMonthlyUsageMapper monthlyUsageMapper;
    private final CourseService courseService;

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
        boolean free = course.getPrice() == null || course.getPrice() <= 0;
        AstAccount assetToUse = null;
        if (!free) {
            if (req.getAssetId() == null) {
                throw ErrorCode.ASSET_INSUFFICIENT.exception();
            }
            assetToUse = loadAndValidateAsset(req.getAssetId(), req.getAccountId(), course, session.getSessionDate());
        }
        int rows = sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
            .setSql("booked = booked + 1, status = IF(booked >= capacity, 'FULL', status)")
            .eq(CourseSession::getId, session.getId())
            .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL)
            .apply("booked < capacity"));
        if (rows == 0) {
            throw ErrorCode.SESSION_SEAT_TAKEN.exception();
        }
        Booking booking = new Booking();
        booking.setBookingNo(generateNo("BK"));
        booking.setCheckinCode(generateCheckinCode());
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
            if (isMonthlyLimited(assetToUse)) {
                occupyMonthly(assetToUse.getId(), session.getSessionDate(), assetToUse.getDailyLimit());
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
    public List<AstAccountVO> listUsableAssets(Long accountId, Long courseId, Long sessionId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null || !COURSE_BOOKABLE_STATUSES.contains(course.getStatus())) {
            throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
        }
        if (course.getPrice() == null || course.getPrice() <= 0) {
            // 公益课无需扣卡
            return List.of();
        }
        Set<Long> allowed = courseService.listCardProductIds(courseId);
        if (allowed.isEmpty()) {
            return List.of();
        }
        LocalDate sessionDate = null;
        if (sessionId != null) {
            CourseSession session = sessionMapper.selectById(sessionId);
            if (session != null) {
                sessionDate = session.getSessionDate();
            }
        }
        List<AstAccount> accounts = assetAccountMapper.selectList(Wrappers.<AstAccount>lambdaQuery()
            .eq(AstAccount::getAccountId, accountId)
            .eq(AstAccount::getStatus, ASSET_ACTIVE)
            .in(AstAccount::getProductId, allowed)
            .gt(AstAccount::getRemainQty, 0)
            .and(w -> w.isNull(AstAccount::getValidTo).or().gt(AstAccount::getValidTo, LocalDateTime.now())));
        List<AstAccountVO> result = new ArrayList<>(accounts.size());
        for (AstAccount account : accounts) {
            if (isMonthlyLimited(account) && sessionDate != null) {
                int used = monthlyUsed(account.getId(), sessionDate);
                if (used >= account.getDailyLimit()) {
                    continue;
                }
                AstAccountVO vo = MapstructUtils.convert(account, AstAccountVO.class);
                vo.setTodayUsedQty(used);
                result.add(vo);
            } else {
                result.add(MapstructUtils.convert(account, AstAccountVO.class));
            }
        }
        // 多权益并存时排序：通兑月卡 → 次卡（有效期近的优先，无有效期排后）→ 单次课垫底
        result.sort(Comparator
            .comparingInt((AstAccountVO v) -> assetTypeRank(v.getAssetType()))
            .thenComparing(AstAccountVO::getValidTo, Comparator.nullsLast(Comparator.naturalOrder())));
        return result;
    }

    /**
     * 权益类型排序权重：月卡 0、次卡 1、单次课 2，其它 3。
     *
     * @param assetType 权益类型
     * @return 排序权重
     */
    private int assetTypeRank(String assetType) {
        if (ASSET_MONTHLY.equals(assetType)) {
            return 0;
        }
        if (ASSET_CARD.equals(assetType)) {
            return 1;
        }
        if (ASSET_SINGLE.equals(assetType)) {
            return 2;
        }
        return 3;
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
        fillBookingDisplay(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    /**
     * 填充预约列表的课程名称与课次时间（列表展示用）。
     *
     * @param records 预约列表
     */
    private void fillBookingDisplay(List<BookingVO> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> courseIds = records.stream()
            .map(BookingVO::getCourseId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> sessionIds = records.stream()
            .map(BookingVO::getSessionId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Course> courseMap = courseIds.isEmpty() ? Map.of()
            : courseMapper.selectBatchIds(courseIds).stream()
                .collect(Collectors.toMap(Course::getId, c -> c));
        Map<Long, CourseSession> sessionMap = sessionIds.isEmpty() ? Map.of()
            : sessionMapper.selectBatchIds(sessionIds).stream()
                .collect(Collectors.toMap(CourseSession::getId, s -> s));
        for (BookingVO vo : records) {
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

    @Override
    public List<BookingVO> listSessionBookings(Long sessionId) {
        return bookingMapper.selectVoList(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getSessionId, sessionId)
            .orderByAsc(Booking::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long checkin(CheckinReq req) {
        Booking booking;
        if (req.getBookingId() != null) {
            booking = bookingMapper.selectById(req.getBookingId());
        } else if (StringUtils.isNotBlank(req.getCheckinCode())) {
            booking = bookingMapper.selectOne(Wrappers.<Booking>lambdaQuery()
                .eq(Booking::getCheckinCode, req.getCheckinCode().trim())
                .last("limit 1"));
            if (booking == null) {
                throw ErrorCode.CHECKIN_CODE_INVALID.exception();
            }
        } else {
            throw ErrorCode.CHECKIN_CODE_INVALID.exception();
        }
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
    public int markNoShowForEndedSessions() {
        LocalDateTime now = LocalDateTime.now();
        // 仅扫描仍处于可预约状态（OPEN/FULL）的课次：已结束（结束时刻 < 当前时间）且未标记完成的，
        // 处理后置为 FINISHED，避免重复扫描。
        List<CourseSession> candidates = sessionMapper.selectList(Wrappers.<CourseSession>lambdaQuery()
            .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL)
            .isNotNull(CourseSession::getSessionDate)
            .isNotNull(CourseSession::getEndTime));
        int count = 0;
        for (CourseSession session : candidates) {
            LocalDateTime end = LocalDateTime.of(session.getSessionDate(), session.getEndTime());
            if (!now.isAfter(end)) {
                continue;
            }
            List<Booking> bookings = bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
                .eq(Booking::getSessionId, session.getId())
                .eq(Booking::getStatus, BOOKING_BOOKED)
                .isNull(Booking::getCheckinAt));
            for (Booking booking : bookings) {
                // 幂等：仅 BOOKED 状态可流转为 NO_SHOW
                int rows = bookingMapper.update(null, Wrappers.<Booking>lambdaUpdate()
                    .set(Booking::getStatus, BOOKING_NO_SHOW)
                    .eq(Booking::getId, booking.getId())
                    .eq(Booking::getStatus, BOOKING_BOOKED));
                if (rows > 0) {
                    // 旷课：结算冻结额度（frozen→used，不退回）；月卡每日额度保持已占用
                    if (booking.getFreezeId() != null) {
                        assetOpsService.settle(booking.getFreezeId());
                    }
                    count++;
                }
            }
            // 课次置为已结束，后续不再扫描（仅当仍为 OPEN/FULL 时更新，避免覆盖其它状态）
            sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
                .set(CourseSession::getStatus, SESSION_FINISHED)
                .eq(CourseSession::getId, session.getId())
                .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL));
        }
        return count;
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
        // 已消费状态（旷课 NO_SHOW / 已完成 COMPLETED）不退权益次数，也不退回月卡每日额度
        boolean consumed = BOOKING_NO_SHOW.equals(booking.getStatus())
            || BOOKING_COMPLETED.equals(booking.getStatus());
        if (booking.getFreezeId() != null && !consumed) {
            assetOpsService.release(booking.getFreezeId());
            releaseMonthlyUsage(booking);
        }
    }

    /**
     * 校验预约所用权益卡：归属、状态、有效期、剩余次数、课程适用性、月卡每日上限。
     *
     * @param assetId    权益账户 ID
     * @param accountId  预约账号
     * @param course     课程
     * @param sessionDate 课次日期（用于月卡每日上限校验，可为空）
     * @return 校验通过的权益账户
     */
    private AstAccount loadAndValidateAsset(Long assetId, Long accountId, Course course, LocalDate sessionDate) {
        AstAccount asset = assetAccountMapper.selectById(assetId);
        if (asset == null || !accountId.equals(asset.getAccountId())) {
            throw ErrorCode.ASSET_NOT_OWNED.exception();
        }
        if (!ASSET_ACTIVE.equals(asset.getStatus())) {
            throw ErrorCode.ASSET_STATE_NOT_ALLOWED.exception();
        }
        if (asset.getValidTo() != null && asset.getValidTo().isBefore(LocalDateTime.now())) {
            throw ErrorCode.ASSET_EXPIRED.exception();
        }
        if (asset.getRemainQty() == null || asset.getRemainQty() <= 0) {
            throw ErrorCode.ASSET_INSUFFICIENT.exception();
        }
        Set<Long> allowed = courseService.listCardProductIds(course.getId());
        if (allowed.isEmpty()) {
            throw ErrorCode.COURSE_CARD_NOT_CONFIGURED.exception();
        }
        if (asset.getProductId() == null || !allowed.contains(asset.getProductId())) {
            throw ErrorCode.ASSET_NOT_APPLICABLE.exception();
        }
        if (isMonthlyLimited(asset) && sessionDate != null
            && monthlyUsed(asset.getId(), sessionDate) >= asset.getDailyLimit()) {
            throw ErrorCode.MONTHLY_DAILY_LIMIT.exception();
        }
        return asset;
    }

    /**
     * 是否为设置了每日上限的通兑月卡。
     */
    private static boolean isMonthlyLimited(AstAccount asset) {
        return asset != null && ASSET_MONTHLY.equals(asset.getAssetType())
            && asset.getDailyLimit() != null && asset.getDailyLimit() > 0;
    }

    /**
     * 查询月卡在指定课次日期的已占次数。
     */
    private int monthlyUsed(Long assetId, LocalDate sessionDate) {
        AstMonthlyUsage usage = monthlyUsageMapper.selectOne(Wrappers.<AstMonthlyUsage>lambdaQuery()
            .eq(AstMonthlyUsage::getAssetId, assetId)
            .eq(AstMonthlyUsage::getSessionDate, sessionDate)
            .last("limit 1"));
        return usage == null || usage.getUsedQty() == null ? 0 : usage.getUsedQty();
    }

    /**
     * 占用月卡每日额度（预约成功时调用，取消时通过 {@link #releaseMonthlyUsage} 退回）。
     */
    private void occupyMonthly(Long assetId, LocalDate sessionDate, Integer limitQty) {
        int limit = limitQty == null ? 0 : limitQty;
        AstMonthlyUsage usage = monthlyUsageMapper.selectOne(Wrappers.<AstMonthlyUsage>lambdaQuery()
            .eq(AstMonthlyUsage::getAssetId, assetId)
            .eq(AstMonthlyUsage::getSessionDate, sessionDate)
            .last("limit 1"));
        if (usage == null) {
            AstMonthlyUsage entity = new AstMonthlyUsage();
            entity.setAssetId(assetId);
            entity.setSessionDate(sessionDate);
            entity.setLimitQty(limit);
            entity.setUsedQty(1);
            try {
                monthlyUsageMapper.insert(entity);
            } catch (DuplicateKeyException e) {
                // 并发插入冲突，转增量更新
                incrementMonthly(assetId, sessionDate, limit);
            }
            return;
        }
        incrementMonthly(assetId, sessionDate, limit);
    }

    /**
     * 增量占用月卡每日额度，超上限则抛出业务异常（依赖唯一键保证并发安全）。
     */
    private void incrementMonthly(Long assetId, LocalDate sessionDate, int limitQty) {
        int rows = monthlyUsageMapper.update(null, Wrappers.<AstMonthlyUsage>lambdaUpdate()
            .setSql("used_qty = used_qty + 1")
            .eq(AstMonthlyUsage::getAssetId, assetId)
            .eq(AstMonthlyUsage::getSessionDate, sessionDate)
            .apply("used_qty < {0}", limitQty));
        if (rows == 0) {
            throw ErrorCode.MONTHLY_DAILY_LIMIT.exception();
        }
    }

    /**
     * 退回月卡每日额度（取消预约时调用）。
     */
    private void releaseMonthly(Long assetId, LocalDate sessionDate) {
        monthlyUsageMapper.update(null, Wrappers.<AstMonthlyUsage>lambdaUpdate()
            .setSql("used_qty = GREATEST(used_qty - 1, 0)")
            .eq(AstMonthlyUsage::getAssetId, assetId)
            .eq(AstMonthlyUsage::getSessionDate, sessionDate)
            .last("limit 1"));
    }

    /**
     * 取消预约时，若使用的是设置每日上限的月卡，退回对应课次日期的已占次数。
     */
    private void releaseMonthlyUsage(Booking booking) {
        if (booking.getAssetId() == null || booking.getSessionDate() == null) {
            return;
        }
        AstAccount asset = assetAccountMapper.selectById(booking.getAssetId());
        if (isMonthlyLimited(asset)) {
            releaseMonthly(asset.getId(), booking.getSessionDate());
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

    /**
     * 生成 8 位数字核销码（全局唯一），冲突时重试。
     *
     * @return 核销码
     */
    private String generateCheckinCode() {
        for (int i = 0; i < 10; i++) {
            String code = String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
            Long count = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
                .eq(Booking::getCheckinCode, code));
            if (count == null || count == 0) {
                return code;
            }
        }
        throw ErrorCode.SYSTEM_BUSY.exception();
    }

}
