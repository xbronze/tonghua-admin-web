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
import com.tonghua.community.module.account.entity.Teacher;
import com.tonghua.community.module.account.mapper.TeacherMapper;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.catalog.api.dto.ClassTermReq;
import com.tonghua.community.module.catalog.api.dto.ClassTermVO;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.entity.Room;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import com.tonghua.community.module.catalog.mapper.RoomMapper;
import com.tonghua.community.module.catalog.service.ClassTermService;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.mapper.OrderMapper;

import java.time.temporal.ChronoUnit;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 班期服务实现。
 *
 * <p>班期不单独维护老师与容量，统一取所属课程的授课教师与人数上限。</p>
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class ClassTermServiceImpl implements ClassTermService {

    private final ClassTermMapper mapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final RoomMapper roomMapper;
    private final CourseSessionMapper sessionMapper;
    private final BookingMapper bookingMapper;
    private final OrderMapper orderMapper;

    @Override
    public PageResult<ClassTermVO> page(ClassTermReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<ClassTerm> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCourseId() != null, ClassTerm::getCourseId, req.getCourseId());
        lqw.eq(req.getCommunityId() != null, ClassTerm::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), ClassTerm::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), ClassTerm::getName, req.getName());
        lqw.orderByDesc(ClassTerm::getStartDate);
        lqw.orderByDesc(ClassTerm::getId);
        Page<ClassTermVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillCourseInfo(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public ClassTermVO getDetail(Long id) {
        ClassTermVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillCourseInfo(Collections.singletonList(vo));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(ClassTermReq req) {
        ClassTerm entity = MapstructUtils.convert(req, ClassTerm.class);
        normalizeTimePrecision(entity);
        entity.setId(null);
        fillRoomName(entity);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(ClassTermReq req) {
        ClassTerm existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        ClassTerm entity = MapstructUtils.convert(req, ClassTerm.class);
        normalizeTimePrecision(entity);
        entity.setId(req.getId());
        fillRoomName(entity);
        mapper.updateById(entity);
    }

    /**
     * 开始/结束时刻仅精确到时分，秒与毫秒统一归零。
     */
    private void normalizeTimePrecision(ClassTerm entity) {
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
        ClassTerm existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertTermUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验班期无下游引用：课次、预约记录、报名订单任一存在均禁止删除。
     *
     * @param id 班期主键
     */
    private void assertTermUnused(Long id) {
        Long sessionCount = sessionMapper.selectCount(Wrappers.<CourseSession>lambdaQuery()
            .eq(CourseSession::getTermId, id));
        if (sessionCount != null && sessionCount > 0) {
            throw ErrorCode.TERM_HAS_SESSION.exception();
        }
        Long bookingCount = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getTermId, id));
        if (bookingCount != null && bookingCount > 0) {
            throw ErrorCode.TERM_HAS_BOOKING.exception();
        }
        Long orderCount = orderMapper.selectCount(Wrappers.<Order>lambdaQuery()
            .eq(Order::getTermId, id));
        if (orderCount != null && orderCount > 0) {
            throw ErrorCode.TERM_HAS_ORDER.exception();
        }
    }

    /**
     * 按场地 ID 填充场地名称快照。
     *
     * @param entity 班期实体
     */
    private void fillRoomName(ClassTerm entity) {
        if (entity.getRoomId() == null) {
            entity.setRoomName(null);
            return;
        }
        Room room = roomMapper.selectById(entity.getRoomId());
        entity.setRoomName(room != null ? room.getName() : null);
    }

    /**
     * 填充班期关联的课程名称、授课老师与课程人数上限。
     *
     * @param records 班期列表
     */
    private void fillCourseInfo(List<ClassTermVO> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> courseIds = records.stream()
            .map(ClassTermVO::getCourseId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (courseIds.isEmpty()) {
            return;
        }
        Map<Long, Course> courseMap = courseMapper.selectByIds(courseIds).stream()
            .collect(Collectors.toMap(Course::getId, Function.identity()));
        Set<Long> teacherIds = new HashSet<>();
        for (ClassTermVO vo : records) {
            Long teacherId = resolveTeacherId(vo, courseMap.get(vo.getCourseId()));
            if (teacherId != null) {
                teacherIds.add(teacherId);
            }
        }
        Map<Long, String> teacherNameMap = teacherIds.isEmpty()
            ? Collections.emptyMap()
            : teacherMapper.selectByIds(teacherIds).stream()
                .collect(Collectors.toMap(Teacher::getId, Teacher::getName));
        for (ClassTermVO vo : records) {
            Course course = courseMap.get(vo.getCourseId());
            if (course == null) {
                continue;
            }
            vo.setCourseName(course.getName());
            vo.setCourseCapacity(course.getCapacity());
            vo.setEnrolledLimit(vo.getCapacity() != null ? vo.getCapacity() : course.getCapacity());
            Long teacherId = resolveTeacherId(vo, course);
            vo.setTeacherName(teacherId == null ? null : teacherNameMap.get(teacherId));
        }
    }

    /**
     * 解析班期实际授课老师：班期有值时优先，否则继承课程老师。
     *
     * @param vo     班期视图
     * @param course 所属课程
     * @return 老师主键，可为空
     */
    private Long resolveTeacherId(ClassTermVO vo, Course course) {
        if (vo.getTeacherId() != null) {
            return vo.getTeacherId();
        }
        return course == null ? null : course.getTeacherId();
    }

}
