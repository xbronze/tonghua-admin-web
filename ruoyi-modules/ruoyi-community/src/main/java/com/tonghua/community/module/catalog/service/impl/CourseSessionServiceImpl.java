package com.tonghua.community.module.catalog.service.impl;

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
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.catalog.api.dto.CourseSessionReq;
import com.tonghua.community.module.catalog.api.dto.CourseSessionVO;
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
import com.tonghua.community.module.catalog.service.CourseSessionService;

import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 时段/班期课次服务实现。
 *
 * <p>授课老师统一取所属课程，时段仅维护排课信息；社区、场地名称、课次序号由服务端自动填充。</p>
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CourseSessionServiceImpl implements CourseSessionService {

    private static final String SESSION_OPEN = "OPEN";
    private static final String SESSION_CANCELLED = "CANCELLED";

    private final CourseSessionMapper mapper;
    private final CourseMapper courseMapper;
    private final RoomMapper roomMapper;
    private final ClassTermMapper termMapper;
    private final BookingMapper bookingMapper;
    private final RescheduleApplyMapper rescheduleApplyMapper;

    @Override
    public PageResult<CourseSessionVO> page(CourseSessionReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<CourseSession> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCourseId() != null, CourseSession::getCourseId, req.getCourseId());
        lqw.eq(req.getTermId() != null, CourseSession::getTermId, req.getTermId());
        lqw.eq(req.getCommunityId() != null, CourseSession::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), CourseSession::getStatus, req.getStatus());
        lqw.eq(req.getSessionDate() != null, CourseSession::getSessionDate, req.getSessionDate());
        lqw.orderByAsc(CourseSession::getSessionDate);
        lqw.orderByAsc(CourseSession::getStartTime);
        Page<CourseSessionVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillCourseName(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CourseSessionVO getDetail(Long id) {
        CourseSessionVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillCourseName(Collections.singletonList(vo));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CourseSessionReq req) {
        CourseSession entity = MapstructUtils.convert(req, CourseSession.class);
        normalizeTimePrecision(entity);
        entity.setId(null);
        fillByCourseAndRoom(entity);
        if (entity.getBooked() == null) {
            entity.setBooked(0);
        }
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus(SESSION_OPEN);
        }
        if (entity.getTermId() != null && entity.getSeqNo() == null) {
            Long exists = mapper.selectCount(Wrappers.<CourseSession>lambdaQuery()
                .eq(CourseSession::getTermId, entity.getTermId())
                .ne(CourseSession::getStatus, SESSION_CANCELLED));
            entity.setSeqNo((exists == null ? 0 : exists.intValue()) + 1);
        }
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CourseSessionReq req) {
        CourseSession existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        CourseSession entity = MapstructUtils.convert(req, CourseSession.class);
        normalizeTimePrecision(entity);
        entity.setId(req.getId());
        fillByCourseAndRoom(entity);
        mapper.updateById(entity);
    }

    /**
     * 开始/结束时刻仅精确到时分，秒与毫秒统一归零。
     */
    private void normalizeTimePrecision(CourseSession entity) {
        if (entity.getStartTime() != null) {
            entity.setStartTime(entity.getStartTime().truncatedTo(ChronoUnit.MINUTES));
        }
        if (entity.getEndTime() != null) {
            entity.setEndTime(entity.getEndTime().truncatedTo(ChronoUnit.MINUTES));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CourseSession existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertSessionUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验课次无下游引用：预约记录、调课申请任一存在均禁止删除。
     *
     * @param id 课次主键
     */
    private void assertSessionUnused(Long id) {
        Long bookingCount = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getSessionId, id));
        if (bookingCount != null && bookingCount > 0) {
            throw ErrorCode.SESSION_HAS_BOOKING.exception();
        }
        Long rescheduleCount = rescheduleApplyMapper.selectCount(Wrappers.<RescheduleApply>lambdaQuery()
            .eq(RescheduleApply::getSessionId, id));
        if (rescheduleCount != null && rescheduleCount > 0) {
            throw ErrorCode.SESSION_HAS_RESCHEDULE.exception();
        }
    }

    /**
     * 以课程的所属社区、场地名称覆盖前端传值，保证数据一致。
     *
     * @param entity 时段实体
     */
    private void fillByCourseAndRoom(CourseSession entity) {
        Course course = courseMapper.selectById(entity.getCourseId());
        if (course == null) {
            throw ErrorCode.COURSE_NOT_AVAILABLE.exception();
        }
        Long communityId = course.getCommunityId();
        if (entity.getTermId() != null) {
            ClassTerm term = termMapper.selectById(entity.getTermId());
            if (term != null && term.getCommunityId() != null) {
                communityId = term.getCommunityId();
            }
        }
        entity.setCommunityId(communityId);
        if (entity.getRoomId() == null) {
            entity.setRoomName(null);
            return;
        }
        Room room = roomMapper.selectById(entity.getRoomId());
        entity.setRoomName(room != null ? room.getName() : null);
    }

    /**
     * 填充课程名称。
     *
     * @param records 时段列表
     */
    private void fillCourseName(List<CourseSessionVO> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> courseIds = records.stream()
            .map(CourseSessionVO::getCourseId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (courseIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = courseMapper.selectByIds(courseIds).stream()
            .collect(Collectors.toMap(Course::getId, Course::getName, (a, b) -> a));
        records.forEach(vo -> vo.setCourseName(nameMap.get(vo.getCourseId())));
    }

}
