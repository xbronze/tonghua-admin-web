package com.tonghua.community.module.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.catalog.api.dto.ClassTermVO;
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;
import com.tonghua.community.module.catalog.api.dto.CourseVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;
import com.tonghua.community.module.catalog.api.dto.RescheduleAuditReq;
import com.tonghua.community.module.catalog.api.dto.RescheduleSubmitReq;
import com.tonghua.community.module.catalog.api.dto.SessionGenerateReq;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.entity.RescheduleApply;
import com.tonghua.community.module.catalog.entity.Room;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import com.tonghua.community.module.catalog.mapper.RescheduleApplyMapper;
import com.tonghua.community.module.catalog.mapper.RoomMapper;
import com.tonghua.community.module.catalog.service.CatalogBizService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 课程与排期业务服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CatalogBizServiceImpl implements CatalogBizService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_OFFLINE = "OFFLINE";
    private static final Set<String> COURSE_STATUSES = Set.of(
        STATUS_DRAFT, STATUS_PUBLISHED, STATUS_OFFLINE);
    private static final String SESSION_OPEN = "OPEN";
    private static final String SESSION_FULL = "FULL";
    private static final String SESSION_CANCELLED = "CANCELLED";
    private static final String TERM_ENROLLING = "ENROLLING";
    private static final String TERM_CANCELLED = "CANCELLED";
    private static final String APPLY_PENDING = "PENDING";
    private static final String APPLY_APPROVED = "APPROVED";
    private static final String APPLY_REJECTED = "REJECTED";
    private static final String BOOKING_BOOKED = "BOOKED";
    private static final String BOOKING_CANCELLED = "CANCELLED";
    private static final String CANCEL_TYPE_TERM = "TERM_CANCEL";

    private final CourseMapper courseMapper;
    private final CourseSessionMapper sessionMapper;
    private final ClassTermMapper termMapper;
    private final RoomMapper roomMapper;
    private final RescheduleApplyMapper rescheduleApplyMapper;
    private final BookingMapper bookingMapper;

    /**
     * 时刻仅精确到时分，秒与毫秒统一归零。
     */
    private static LocalTime truncateToMinute(LocalTime time) {
        return time == null ? null : time.truncatedTo(ChronoUnit.MINUTES);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCourseStatus(Long id, String status) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
        }
        String target = StringUtils.isBlank(status) ? "" : status.trim().toUpperCase();
        if (!COURSE_STATUSES.contains(target)) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        courseMapper.update(null, Wrappers.<Course>lambdaUpdate()
            .set(Course::getStatus, target)
            .eq(Course::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int generateSessions(SessionGenerateReq req) {
        // 时刻仅精确到时分，秒与毫秒统一归零
        LocalTime startTime = truncateToMinute(req.getStartTime());
        LocalTime endTime = truncateToMinute(req.getEndTime());
        if (!endTime.isAfter(startTime)) {
            throw ErrorCode.CROSS_DAY_SESSION.exception();
        }
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        Course course = courseMapper.selectById(req.getCourseId());
        if (course == null) {
            throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
        }
        ClassTerm term = null;
        if (req.getTermId() != null) {
            term = termMapper.selectById(req.getTermId());
            if (term == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
        }
        Set<Integer> weekdays = parseWeekdays(req.getWeekdays());
        String roomName = null;
        if (req.getRoomId() != null) {
            Room room = roomMapper.selectById(req.getRoomId());
            roomName = room != null ? room.getName() : null;
        }
        List<CourseSession> sessions = new ArrayList<>();
        int seq = req.getSeqStart() == null ? 1 : req.getSeqStart();
        LocalDate cursor = req.getStartDate();
        while (!cursor.isAfter(req.getEndDate())) {
            if (weekdays.contains(cursor.getDayOfWeek().getValue())) {
                assertNoConflict(req.getRoomId(), cursor,
                    startTime, endTime, null);
                CourseSession session = new CourseSession();
                session.setCourseId(course.getId());
                session.setTermId(req.getTermId());
                session.setCommunityId(course.getCommunityId());
                session.setRoomId(req.getRoomId());
                session.setRoomName(roomName);
                session.setSessionDate(cursor);
                session.setStartTime(startTime);
                session.setEndTime(endTime);
                session.setCapacity(req.getCapacity());
                session.setBooked(0);
                session.setStatus(SESSION_OPEN);
                if (req.getTermId() != null) {
                    session.setSeqNo(seq++);
                }
                sessionMapper.insert(session);
                sessions.add(session);
            }
            cursor = cursor.plusDays(1);
        }
        if (term != null && !sessions.isEmpty()) {
            // 课次总数按班期下实际有效课次重算（含此前已有课次），不能用本次批量数覆盖
            Long liveCount = sessionMapper.selectCount(Wrappers.<CourseSession>lambdaQuery()
                .eq(CourseSession::getTermId, term.getId())
                .ne(CourseSession::getStatus, SESSION_CANCELLED));
            termMapper.update(null, Wrappers.<ClassTerm>lambdaUpdate()
                .set(ClassTerm::getTotalSessions, liveCount == null ? 0 : liveCount.intValue())
                .eq(ClassTerm::getId, term.getId()));
        }
        return sessions.size();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelSession(Long id, String reason) {
        CourseSession session = sessionMapper.selectById(id);
        if (session == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (SESSION_CANCELLED.equals(session.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
            .set(CourseSession::getStatus, SESSION_CANCELLED)
            .set(CourseSession::getCancelReason, reason)
            .eq(CourseSession::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelTerm(Long id, String reason) {
        ClassTerm term = termMapper.selectById(id);
        if (term == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        termMapper.update(null, Wrappers.<ClassTerm>lambdaUpdate()
            .set(ClassTerm::getStatus, TERM_CANCELLED)
            .set(ClassTerm::getCancelReason, reason)
            .eq(ClassTerm::getId, id));
        sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
            .set(CourseSession::getStatus, SESSION_CANCELLED)
            .set(CourseSession::getCancelReason, reason)
            .eq(CourseSession::getTermId, id)
            .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL));
        cancelTermBookings(id);
        // 整班取消：报名人数清零
        termMapper.update(null, Wrappers.<ClassTerm>lambdaUpdate()
            .set(ClassTerm::getEnrolled, 0)
            .eq(ClassTerm::getId, id));
    }

    /**
     * 取消班期时撤销该班期下所有未核销预约，并释放对应课次名额。
     *
     * <p>已核销与已旷课的预约保留，对应权益视为已消费。</p>
     *
     * @param termId 班期
     */
    private void cancelTermBookings(Long termId) {
        List<Booking> bookings = bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getTermId, termId)
            .eq(Booking::getStatus, BOOKING_BOOKED));
        for (Booking booking : bookings) {
            int rows = bookingMapper.update(null, Wrappers.<Booking>lambdaUpdate()
                .set(Booking::getStatus, BOOKING_CANCELLED)
                .set(Booking::getCancelAt, LocalDateTime.now())
                .set(Booking::getCancelType, CANCEL_TYPE_TERM)
                .eq(Booking::getId, booking.getId())
                .eq(Booking::getStatus, BOOKING_BOOKED));
            if (rows > 0) {
                sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
                    .setSql("booked = booked - 1")
                    .eq(CourseSession::getId, booking.getSessionId())
                    .gt(CourseSession::getBooked, 0));
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitReschedule(RescheduleSubmitReq req) {
        CourseSession session = sessionMapper.selectById(req.getSessionId());
        if (session == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        Course course = courseMapper.selectById(session.getCourseId());
        if (course == null || !req.getTeacherId().equals(course.getTeacherId())) {
            throw ErrorCode.SESSION_NOT_OWNED.exception();
        }
        if (SESSION_CANCELLED.equals(session.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        Long pending = rescheduleApplyMapper.selectCount(Wrappers.<RescheduleApply>lambdaQuery()
            .eq(RescheduleApply::getSessionId, req.getSessionId())
            .eq(RescheduleApply::getStatus, APPLY_PENDING));
        if (pending != null && pending > 0) {
            throw ErrorCode.REPEAT_SUBMIT.exception();
        }
        assertNoConflict(session.getRoomId(), req.getExpectDate(),
            req.getExpectStart(), req.getExpectEnd(), session.getId());
        RescheduleApply apply = new RescheduleApply();
        apply.setSessionId(session.getId());
        apply.setTeacherId(req.getTeacherId());
        apply.setReason(req.getReason());
        apply.setExpectDate(req.getExpectDate());
        apply.setExpectStart(req.getExpectStart());
        apply.setExpectEnd(req.getExpectEnd());
        apply.setAffectedCount(session.getBooked() == null ? 0 : session.getBooked());
        apply.setStatus(APPLY_PENDING);
        rescheduleApplyMapper.insert(apply);
        return apply.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReschedule(RescheduleAuditReq req, Long auditorId) {
        RescheduleApply apply = rescheduleApplyMapper.selectById(req.getId());
        if (apply == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!APPLY_PENDING.equals(apply.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        if (approved) {
            CourseSession session = sessionMapper.selectById(apply.getSessionId());
            if (session == null) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
            assertNoConflict(session.getRoomId(), apply.getExpectDate(),
                apply.getExpectStart(), apply.getExpectEnd(), session.getId());
            sessionMapper.update(null, Wrappers.<CourseSession>lambdaUpdate()
                .set(CourseSession::getSessionDate, apply.getExpectDate())
                .set(CourseSession::getStartTime, truncateToMinute(apply.getExpectStart()))
                .set(CourseSession::getEndTime, truncateToMinute(apply.getExpectEnd()))
                .eq(CourseSession::getId, session.getId()));
        }
        rescheduleApplyMapper.update(null, Wrappers.<RescheduleApply>lambdaUpdate()
            .set(RescheduleApply::getStatus, approved ? APPLY_APPROVED : APPLY_REJECTED)
            .set(RescheduleApply::getAuditBy, auditorId)
            .set(RescheduleApply::getAuditAt, LocalDateTime.now())
            .set(RescheduleApply::getAuditRemark, req.getRemark())
            .eq(RescheduleApply::getId, apply.getId()));
    }

    @Override
    public List<RescheduleApplyVO> listRescheduleByTeacher(Long teacherId) {
        return rescheduleApplyMapper.selectVoList(Wrappers.<RescheduleApply>lambdaQuery()
            .eq(RescheduleApply::getTeacherId, teacherId)
            .orderByDesc(RescheduleApply::getId));
    }

    @Override
    public PageResult<CourseVO> pageOnlineCourses(CourseReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Course> lqw = Wrappers.lambdaQuery();
        lqw.eq(Course::getStatus, STATUS_PUBLISHED);
        lqw.eq(req.getCommunityId() != null, Course::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getCategory()), Course::getCategory, req.getCategory());
        // 适合人群为多选逗号串存储；为空代表适合所有人群，筛选时也要命中
        if (StringUtils.isNotBlank(req.getAudience())) {
            lqw.and(w -> w.isNull(Course::getAudience)
                .or().eq(Course::getAudience, "")
                .or().apply("FIND_IN_SET({0}, audience)", req.getAudience()));
        }
        lqw.eq(StringUtils.isNotBlank(req.getForm()), Course::getForm, req.getForm());
        lqw.like(StringUtils.isNotBlank(req.getName()), Course::getName, req.getName());
        lqw.orderByDesc(Course::getId);
        Page<CourseVO> page = courseMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public List<CourseSessionVO> listBookableSessions(Long courseId, LocalDate date) {
        return sessionMapper.selectVoList(Wrappers.<CourseSession>lambdaQuery()
            .eq(CourseSession::getCourseId, courseId)
            .eq(date != null, CourseSession::getSessionDate, date)
            .ge(CourseSession::getSessionDate, LocalDate.now())
            .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL)
            .orderByAsc(CourseSession::getSessionDate)
            .orderByAsc(CourseSession::getStartTime));
    }

    @Override
    public List<ClassTermVO> listEnrollingTerms(Long communityId) {
        List<ClassTermVO> list = termMapper.selectVoList(Wrappers.<ClassTerm>lambdaQuery()
            .eq(communityId != null, ClassTerm::getCommunityId, communityId)
            .eq(ClassTerm::getStatus, TERM_ENROLLING)
            .and(w -> w.isNull(ClassTerm::getEnrollDeadline)
                .or().gt(ClassTerm::getEnrollDeadline, LocalDateTime.now()))
            .orderByAsc(ClassTerm::getStartDate));
        fillIsFree(list);
        return list;
    }

    @Override
    public List<ClassTermVO> listTermsByCourseId(Long courseId) {
        List<ClassTermVO> list = termMapper.selectVoList(Wrappers.<ClassTerm>lambdaQuery()
            .eq(ClassTerm::getCourseId, courseId)
            .eq(ClassTerm::getStatus, TERM_ENROLLING)
            .and(w -> w.isNull(ClassTerm::getEnrollDeadline)
                .or().gt(ClassTerm::getEnrollDeadline, LocalDateTime.now()))
            .orderByAsc(ClassTerm::getStartDate));
        fillIsFree(list);
        return list;
    }

    /**
     * 批量填充 isFree（公益/免费班期 = price 为 null 或 0）。
     */
    private void fillIsFree(List<ClassTermVO> list) {
        if (list == null) {
            return;
        }
        for (ClassTermVO vo : list) {
            vo.setIsFree(vo.getPrice() == null || vo.getPrice() == 0L);
        }
    }

    /**
     * 解析上课周次。
     *
     * @param weekdays 逗号分隔的周次
     * @return 周次集合
     */
    private Set<Integer> parseWeekdays(String weekdays) {
        Set<Integer> result = new HashSet<>();
        Arrays.stream(weekdays.split(","))
            .map(String::trim)
            .filter(StringUtils::isNotBlank)
            .forEach(item -> {
                try {
                    int value = Integer.parseInt(item);
                    if (value < 1 || value > 7) {
                        throw ErrorCode.PARAM_INVALID.exception();
                    }
                    result.add(value);
                } catch (NumberFormatException e) {
                    throw ErrorCode.PARAM_INVALID.exception();
                }
            });
        if (result.isEmpty()) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        return result;
    }

    /**
     * 校验场地时间冲突。
     *
     * @param roomId    场地，可为空
     * @param date      日期
     * @param start     开始时刻
     * @param end       结束时刻
     * @param excludeId 排除的时段主键
     */
    private void assertNoConflict(Long roomId, LocalDate date,
                                  java.time.LocalTime start, java.time.LocalTime end, Long excludeId) {
        if (roomId == null) {
            return;
        }
        Long roomConflict = sessionMapper.selectCount(Wrappers.<CourseSession>lambdaQuery()
            .eq(CourseSession::getRoomId, roomId)
            .eq(CourseSession::getSessionDate, date)
            .in(CourseSession::getStatus, SESSION_OPEN, SESSION_FULL)
            .lt(CourseSession::getStartTime, end)
            .gt(CourseSession::getEndTime, start)
            .ne(excludeId != null, CourseSession::getId, excludeId));
        if (roomConflict != null && roomConflict > 0) {
            throw ErrorCode.ROOM_TIME_CONFLICT.exception();
        }
    }

}
