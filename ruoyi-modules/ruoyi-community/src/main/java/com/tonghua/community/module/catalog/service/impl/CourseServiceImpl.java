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
import com.tonghua.community.module.catalog.api.dto.CourseReq;
import com.tonghua.community.module.catalog.api.dto.CourseVO;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.service.CourseService;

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

    @Override
    public PageResult<CourseVO> page(CourseReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Course> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, Course::getCommunityId, req.getCommunityId());
        lqw.eq(req.getTeacherId() != null, Course::getTeacherId, req.getTeacherId());
        lqw.eq(StringUtils.isNotBlank(req.getCategory()), Course::getCategory, req.getCategory());
        lqw.eq(StringUtils.isNotBlank(req.getForm()), Course::getForm, req.getForm());
        lqw.eq(StringUtils.isNotBlank(req.getAudience()), Course::getAudience, req.getAudience());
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
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Course existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        mapper.deleteById(id);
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
