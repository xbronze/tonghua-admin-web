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
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseVO;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.CourseCard;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseCardMapper;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import com.tonghua.community.module.catalog.service.CourseService;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 课程服务实现。
 *
 * <p>课程为商品模板，状态由管理员手动维护；开课/结束时间由班期管理。</p>
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private static final String STATUS_DRAFT = "DRAFT";
    private static final String STATUS_PUBLISHED = "PUBLISHED";
    private static final String STATUS_OFFLINE = "OFFLINE";
    private static final Set<String> COURSE_STATUSES = Set.of(
        STATUS_DRAFT, STATUS_PUBLISHED, STATUS_OFFLINE);

    private final CourseMapper mapper;
    private final CourseCardMapper courseCardMapper;
    private final ClassTermMapper termMapper;
    private final CourseSessionMapper sessionMapper;
    private final BookingMapper bookingMapper;

    @Override
    public PageResult<CourseVO> page(CourseReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Course> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, Course::getCommunityId, req.getCommunityId());
        lqw.eq(req.getTeacherId() != null, Course::getTeacherId, req.getTeacherId());
        lqw.eq(StringUtils.isNotBlank(req.getCategory()), Course::getCategory, req.getCategory());
        lqw.eq(StringUtils.isNotBlank(req.getForm()), Course::getForm, req.getForm());
        // 适合人群为多选逗号串存储；为空代表适合所有人群，筛选时也要命中
        if (StringUtils.isNotBlank(req.getAudience())) {
            lqw.and(w -> w.isNull(Course::getAudience)
                .or().eq(Course::getAudience, "")
                .or().apply("FIND_IN_SET({0}, audience)", req.getAudience()));
        }
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Course::getStatus, req.getStatus());
        lqw.eq(req.getPublicFlag() != null, Course::getPublicFlag, req.getPublicFlag());
        lqw.like(StringUtils.isNotBlank(req.getName()), Course::getName, req.getName());
        lqw.orderByDesc(Course::getId);
        Page<CourseVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CourseVO getDetail(Long id) {
        CourseVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CourseReq req) {
        Course entity = MapstructUtils.convert(req, Course.class);
        entity.setId(null);
        normalize(entity);
        mapper.insert(entity);
        syncCards(entity.getId(), entity.getCardTypes());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CourseReq req) {
        Course existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        Course entity = MapstructUtils.convert(req, Course.class);
        entity.setId(req.getId());
        normalize(entity);
        mapper.updateById(entity);
        syncCards(req.getId(), entity.getCardTypes());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Course existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertCourseUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验课程无下游引用：班期、课次、预约记录任一存在均禁止删除。
     *
     * @param id 课程主键
     */
    private void assertCourseUnused(Long id) {
        Long termCount = termMapper.selectCount(Wrappers.<ClassTerm>lambdaQuery()
            .eq(ClassTerm::getCourseId, id));
        if (termCount != null && termCount > 0) {
            throw ErrorCode.COURSE_HAS_TERM.exception();
        }
        Long sessionCount = sessionMapper.selectCount(Wrappers.<CourseSession>lambdaQuery()
            .eq(CourseSession::getCourseId, id));
        if (sessionCount != null && sessionCount > 0) {
            throw ErrorCode.COURSE_HAS_SESSION.exception();
        }
        Long bookingCount = bookingMapper.selectCount(Wrappers.<Booking>lambdaQuery()
            .eq(Booking::getCourseId, id));
        if (bookingCount != null && bookingCount > 0) {
            throw ErrorCode.COURSE_HAS_BOOKING.exception();
        }
    }

    @Override
    public Set<Long> listCardProductIds(Long courseId) {
        List<CourseCard> rows = courseCardMapper.selectList(
            Wrappers.<CourseCard>lambdaQuery().eq(CourseCard::getCourseId, courseId));
        if (!rows.isEmpty()) {
            Set<Long> ids = new LinkedHashSet<>();
            for (CourseCard row : rows) {
                ids.add(row.getProductId());
            }
            return ids;
        }
        // 兜底：兼容尚未回填关联表的存量数据，解析 Course.card_types CSV
        Course course = mapper.selectById(courseId);
        if (course == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return parseCsvIds(course.getCardTypes());
    }

    /**
     * 重建课程与卡种商品的关联（先物理删除再插入，避免软删与唯一键冲突）。
     *
     * @param courseId      课程 ID
     * @param cardTypesCsv  卡种商品 ID CSV
     */
    private void syncCards(Long courseId, String cardTypesCsv) {
        courseCardMapper.deleteByCourseId(courseId);
        for (Long productId : parseCsvIds(cardTypesCsv)) {
            CourseCard relation = new CourseCard();
            relation.setCourseId(courseId);
            relation.setProductId(productId);
            courseCardMapper.insert(relation);
        }
    }

    /**
     * 解析逗号分隔的 ID 字符串，忽略空值与非法值，保持顺序去重。
     *
     * @param csv CSV 字符串
     * @return ID 集合
     */
    private static Set<Long> parseCsvIds(String csv) {
        Set<Long> ids = new LinkedHashSet<>();
        if (StringUtils.isBlank(csv)) {
            return ids;
        }
        for (String token : csv.split(",")) {
            String t = token.trim();
            if (t.isEmpty()) {
                continue;
            }
            try {
                ids.add(Long.valueOf(t));
            } catch (NumberFormatException ignore) {
                // 忽略非法片段
            }
        }
        return ids;
    }

    /**
     * 归一化课程公益课价格与状态。
     *
     * @param entity 课程实体
     */
    private void normalize(Course entity) {
        if (entity.getPublicFlag() == null) {
            entity.setPublicFlag(0);
        }
        if (entity.getPublicFlag() == 1) {
            entity.setPrice(0L);
        } else if (entity.getPrice() == null) {
            entity.setPrice(0L);
        }
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus(STATUS_DRAFT);
        }
        if (!COURSE_STATUSES.contains(entity.getStatus())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
    }

}
