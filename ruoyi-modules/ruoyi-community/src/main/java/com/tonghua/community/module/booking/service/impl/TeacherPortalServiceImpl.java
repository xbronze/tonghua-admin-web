package com.tonghua.community.module.booking.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.common.resident.ResidentLoginHelper;
import com.tonghua.community.common.resident.TeacherLoginHelper;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.Teacher;
import com.tonghua.community.module.account.enums.EnableStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.TeacherMapper;
import com.tonghua.community.module.asset.entity.AstAccount;
import com.tonghua.community.module.asset.mapper.AstAccountMapper;
import com.tonghua.community.module.booking.api.dto.CheckinReq;
import com.tonghua.community.module.booking.api.dto.TeacherCheckinReq;
import com.tonghua.community.module.booking.api.dto.TeacherCheckinResultVO;
import com.tonghua.community.module.booking.api.dto.TeacherHistoryVO;
import com.tonghua.community.module.booking.api.dto.TeacherRosterStudentVO;
import com.tonghua.community.module.booking.api.dto.TeacherRosterVO;
import com.tonghua.community.module.booking.api.dto.TeacherScheduleVO;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.booking.service.BookingBizService;
import com.tonghua.community.module.booking.service.TeacherPortalService;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 小程序老师端业务服务实现。
 *
 * @author tonghua
 */
@RequiredArgsConstructor
@Service
public class TeacherPortalServiceImpl implements TeacherPortalService {

    private static final String BOOKING_CANCELLED = "CANCELLED";
    private static final String BOOKING_COMPLETED = "COMPLETED";
    private static final String BOOKING_NO_SHOW = "NO_SHOW";
    private static final String BOOKING_ABSENT = "ABSENT";
    private static final String ASSET_MONTHLY = "MONTHLY";
    private static final String ASSET_CARD = "CARD";
    private static final String ASSET_SINGLE = "SINGLE";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final TeacherMapper teacherMapper;
    private final AccountMapper accountMapper;
    private final CourseSessionMapper sessionMapper;
    private final CourseMapper courseMapper;
    private final ClassTermMapper termMapper;
    private final BookingMapper bookingMapper;
    private final AstAccountMapper astAccountMapper;
    private final BookingBizService bookingBizService;

    @Override
    public List<TeacherScheduleVO> listSchedule(LocalDate date) {
        Teacher teacher = requireCurrentTeacher();
        List<CourseSession> owned = sessionMapper.selectTeacherSessionsByDate(teacher.getId(), date);
        Map<Long, Long> arrivedMap = loadArrivedCounts(owned);
        return owned.stream()
            .map(session -> buildScheduleVO(session, arrivedMap.getOrDefault(session.getId(), 0L)))
            .sorted(Comparator.comparing(TeacherScheduleVO::getTimeText))
            .collect(Collectors.toList());
    }

    @Override
    public List<TeacherScheduleVO> listUpcoming() {
        Teacher teacher = requireCurrentTeacher();
        List<CourseSession> owned = sessionMapper.selectTeacherUpcomingSessions(teacher.getId(), LocalDate.now());
        Map<Long, Long> arrivedMap = loadArrivedCounts(owned);
        return owned.stream()
            .map(session -> buildScheduleVO(session, arrivedMap.getOrDefault(session.getId(), 0L)))
            .collect(Collectors.toList());
    }

    @Override
    public TeacherRosterVO getRoster(Long sessionId) {
        Teacher teacher = requireCurrentTeacher();
        CourseSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!Objects.equals(teacher.getId(), resolveSessionTeacherId(session))) {
            throw ErrorCode.SESSION_NOT_OWNED.exception();
        }
        List<Booking> bookings = bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getSessionId, sessionId)
            .ne(Booking::getStatus, BOOKING_CANCELLED)
            .orderByAsc(Booking::getId));
        TeacherRosterVO vo = new TeacherRosterVO();
        vo.setSession(buildScheduleVO(session, countCompleted(bookings)));
        vo.setStudents(buildStudents(bookings));
        return vo;
    }

    @Override
    public TeacherCheckinResultVO checkinManual(TeacherCheckinReq req) {
        if (req.getBookingId() == null) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        Teacher teacher = requireCurrentTeacher();
        Booking booking = bookingMapper.selectById(req.getBookingId());
        if (booking == null) {
            throw ErrorCode.BOOKING_NOT_FOUND.exception();
        }
        CourseSession session = sessionMapper.selectById(booking.getSessionId());
        if (session == null || !Objects.equals(teacher.getId(), resolveSessionTeacherId(session))) {
            throw ErrorCode.SESSION_NOT_OWNED.exception();
        }
        bookingBizService.checkin(buildCheckinReq(booking.getId(), teacher, "MANUAL"));
        return buildResult(booking, session);
    }

    @Override
    public TeacherCheckinResultVO checkinByCode(TeacherCheckinReq req) {
        if (StringUtils.isBlank(req.getCode())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        Teacher teacher = requireCurrentTeacher();
        Booking booking = bookingMapper.selectOne(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getCheckinCode, req.getCode().trim())
            .last("limit 1"));
        if (booking == null) {
            throw ErrorCode.CHECKIN_CODE_INVALID.exception();
        }
        CourseSession session = sessionMapper.selectById(booking.getSessionId());
        if (session == null || !Objects.equals(teacher.getId(), resolveSessionTeacherId(session))) {
            throw ErrorCode.SESSION_NOT_OWNED.exception();
        }
        bookingBizService.checkin(buildCheckinReq(booking.getId(), teacher, "NUM"));
        return buildResult(booking, session);
    }

    @Override
    public List<TeacherHistoryVO> listHistory() {
        Teacher teacher = requireCurrentTeacher();
        List<CourseSession> owned = sessionMapper.selectTeacherHistorySessions(teacher.getId(), LocalDate.now());
        if (owned.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, List<Booking>> bookingsBySession = bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
                .in(Booking::getSessionId, owned.stream().map(CourseSession::getId).collect(Collectors.toList()))
                .ne(Booking::getStatus, BOOKING_CANCELLED))
            .stream()
            .collect(Collectors.groupingBy(Booking::getSessionId));
        return owned.stream().map(session -> {
            TeacherHistoryVO vo = new TeacherHistoryVO();
            vo.setId(session.getId());
            vo.setDateText(session.getSessionDate() == null ? "" : DATE_FORMATTER.format(session.getSessionDate()));
            vo.setTimeText(buildTimeText(session));
            vo.setCourseName(resolveCourseName(session.getCourseId()));
            List<Booking> bookings = bookingsBySession.getOrDefault(session.getId(), Collections.emptyList());
            vo.setAttended(bookings.stream().filter(b -> BOOKING_COMPLETED.equals(b.getStatus())).count());
            vo.setAbsent(bookings.stream()
                .filter(b -> BOOKING_NO_SHOW.equals(b.getStatus()) || BOOKING_ABSENT.equals(b.getStatus()))
                .count());
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 获取当前登录教师：支持独立教师账号（tch_ 前缀）与绑定居民账号两种登录态。
     *
     * @return 老师档案
     */
    private Teacher requireCurrentTeacher() {
        Long teacherId = TeacherLoginHelper.currentTeacherId();
        if (teacherId != null) {
            Teacher teacher = teacherMapper.selectById(teacherId);
            if (teacher == null || !EnableStatus.ENABLED.name().equals(teacher.getStatus())) {
                throw ErrorCode.NOT_TEACHER.exception();
            }
            return teacher;
        }
        Long accountId = ResidentLoginHelper.requireAccountId();
        Teacher teacher = teacherMapper.selectOne(Wrappers.<Teacher>lambdaQuery()
            .eq(Teacher::getAccountId, accountId)
            .eq(Teacher::getStatus, EnableStatus.ENABLED.name())
            .last("limit 1"));
        if (teacher == null) {
            throw ErrorCode.NOT_TEACHER.exception();
        }
        return teacher;
    }

    /**
     * 解析课次的授课老师：班期配置优先，否则继承课程老师。
     *
     * @param session 课次
     * @return 老师主键，无法确定返回 null
     */
    private Long resolveSessionTeacherId(CourseSession session) {
        if (session.getTermId() != null) {
            ClassTerm term = termMapper.selectById(session.getTermId());
            if (term != null && term.getTeacherId() != null) {
                return term.getTeacherId();
            }
        }
        if (session.getCourseId() != null) {
            Course course = courseMapper.selectById(session.getCourseId());
            if (course != null) {
                return course.getTeacherId();
            }
        }
        return null;
    }

    /**
     * 构造课表条目。
     *
     * @param session 课次
     * @param arrived 已到人数
     * @return 课表条目
     */
    private TeacherScheduleVO buildScheduleVO(CourseSession session, long arrived) {
        TeacherScheduleVO vo = new TeacherScheduleVO();
        vo.setId(session.getId());
        vo.setDateText(session.getSessionDate() == null ? "" : DATE_FORMATTER.format(session.getSessionDate()));
        vo.setTimeText(buildTimeText(session));
        vo.setCourseName(resolveCourseName(session.getCourseId()));
        vo.setPlaceText(session.getRoomName());
        vo.setBooked(session.getBooked());
        vo.setArrived((int) arrived);
        vo.setCapacity(session.getCapacity());
        vo.setStatus(session.getStatus());
        return vo;
    }

    /**
     * 统计已核销（到课）人数。
     *
     * @param bookings 预约列表
     * @return 到课人数
     */
    private long countCompleted(List<Booking> bookings) {
        return bookings.stream().filter(b -> BOOKING_COMPLETED.equals(b.getStatus())).count();
    }

    /**
     * 批量统计课次到课人数。
     *
     * @param sessions 课次列表
     * @return 课次主键 → 到课人数
     */
    private Map<Long, Long> loadArrivedCounts(List<CourseSession> sessions) {
        if (sessions.isEmpty()) {
            return Collections.emptyMap();
        }
        return bookingMapper.selectList(Wrappers.<Booking>lambdaQuery()
                .in(Booking::getSessionId, sessions.stream().map(CourseSession::getId).collect(Collectors.toList()))
                .ne(Booking::getStatus, BOOKING_CANCELLED))
            .stream()
            .collect(Collectors.groupingBy(Booking::getSessionId,
                Collectors.filtering(b -> BOOKING_COMPLETED.equals(b.getStatus()), Collectors.counting())));
    }

    /**
     * 构造学员名单。
     *
     * @param bookings 预约列表
     * @return 学员条目列表
     */
    private List<TeacherRosterStudentVO> buildStudents(List<Booking> bookings) {
        if (bookings.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Account> accounts = loadAccounts(
            bookings.stream().map(Booking::getAccountId).collect(Collectors.toSet()));
        Map<Long, AstAccount> assets = loadAssets(
            bookings.stream().map(Booking::getAssetId).filter(Objects::nonNull).collect(Collectors.toSet()));
        return bookings.stream().map(booking -> {
            TeacherRosterStudentVO vo = new TeacherRosterStudentVO();
            vo.setBookingId(booking.getId());
            Account account = accounts.get(booking.getAccountId());
            // 上课人：关联上课人优先，否则为账号本人
            vo.setStudentName(booking.getRelatedId() != null && StringUtils.isNotBlank(booking.getRelatedName())
                ? booking.getRelatedName()
                : (account != null ? account.getRealName() : ""));
            vo.setRelatedName(account != null ? account.getRealName() : "");
            vo.setAssetTypeText(resolveAssetTypeText(assets.get(booking.getAssetId())));
            vo.setStatus(booking.getStatus());
            vo.setCheckinTimeText(booking.getCheckinAt() == null ? "" : TIME_FORMATTER.format(booking.getCheckinAt()));
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 构造核销结果。
     *
     * @param booking 预约
     * @param session 课次
     * @return 核销结果
     */
    private TeacherCheckinResultVO buildResult(Booking booking, CourseSession session) {
        TeacherCheckinResultVO vo = new TeacherCheckinResultVO();
        vo.setSuccess(true);
        vo.setMessage("核销成功");
        Account account = accountMapper.selectById(booking.getAccountId());
        vo.setStudentName(booking.getRelatedId() != null && StringUtils.isNotBlank(booking.getRelatedName())
            ? booking.getRelatedName()
            : (account != null ? account.getRealName() : ""));
        vo.setCourseName(resolveCourseName(session.getCourseId()));
        vo.setTimeText(buildTimeText(session));
        return vo;
    }

    /**
     * 构造老师端核销请求。
     *
     * @param bookingId   预约主键
     * @param teacher     老师档案
     * @param checkinType 核销方式：MANUAL/NUM
     * @return 核销请求
     */
    private CheckinReq buildCheckinReq(Long bookingId, Teacher teacher, String checkinType) {
        CheckinReq req = new CheckinReq();
        req.setBookingId(bookingId);
        req.setOperatorId(teacher.getId());
        req.setOperatorRole("TEACHER");
        req.setCheckinType(checkinType);
        return req;
    }

    /**
     * 解析权益类型文案。
     *
     * @param asset 权益账户
     * @return 类型文案
     */
    private String resolveAssetTypeText(AstAccount asset) {
        if (asset == null) {
            return "免费";
        }
        return switch (asset.getAssetType()) {
            case ASSET_MONTHLY -> "通兑月卡";
            case ASSET_CARD -> "次卡";
            case ASSET_SINGLE -> "单次票";
            default -> "免费";
        };
    }

    /**
     * 构造上课时段文案。
     *
     * @param session 课次
     * @return HH:mm-HH:mm
     */
    private String buildTimeText(CourseSession session) {
        if (session.getStartTime() == null || session.getEndTime() == null) {
            return "";
        }
        return TIME_FORMATTER.format(session.getStartTime()) + "-" + TIME_FORMATTER.format(session.getEndTime());
    }

    /**
     * 查询课程名称。
     *
     * @param courseId 课程主键
     * @return 课程名称，不存在返回空串
     */
    private String resolveCourseName(Long courseId) {
        if (courseId == null) {
            return "";
        }
        Course course = courseMapper.selectById(courseId);
        return course != null ? course.getName() : "";
    }

    /**
     * 批量加载账号。
     *
     * @param accountIds 账号主键集合
     * @return 账号映射
     */
    private Map<Long, Account> loadAccounts(Collection<Long> accountIds) {
        if (accountIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return accountMapper.selectByIds(accountIds).stream()
            .collect(Collectors.toMap(Account::getId, Function.identity(), (a, b) -> a));
    }

    /**
     * 批量加载权益账户。
     *
     * @param assetIds 权益主键集合
     * @return 权益映射
     */
    private Map<Long, AstAccount> loadAssets(Collection<Long> assetIds) {
        if (assetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return astAccountMapper.selectByIds(assetIds).stream()
            .collect(Collectors.toMap(AstAccount::getId, Function.identity(), (a, b) -> a));
    }

}
