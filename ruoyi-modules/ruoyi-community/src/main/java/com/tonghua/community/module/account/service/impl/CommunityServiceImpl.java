package com.tonghua.community.module.account.service.impl;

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
import com.tonghua.community.module.account.api.dto.CommunityReq;
import com.tonghua.community.module.account.api.dto.CommunityVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.Community;
import com.tonghua.community.module.account.enums.EnableStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.CommunityMapper;
import com.tonghua.community.module.account.service.CommunityService;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.Course;
import com.tonghua.community.module.catalog.entity.Room;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseMapper;
import com.tonghua.community.module.catalog.mapper.RoomMapper;

import java.util.List;

/**
 * 社区（站点）服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CommunityServiceImpl implements CommunityService {

    private final CommunityMapper communityMapper;
    private final AccountMapper accountMapper;
    private final CourseMapper courseMapper;
    private final RoomMapper roomMapper;
    private final ClassTermMapper classTermMapper;

    @Override
    public PageResult<CommunityVO> page(CommunityReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Community> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(req.getCommunityCode()), Community::getCommunityCode, req.getCommunityCode());
        lqw.like(StringUtils.isNotBlank(req.getName()), Community::getName, req.getName());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Community::getStatus, req.getStatus());
        lqw.orderByDesc(Community::getId);
        Page<CommunityVO> page = communityMapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CommunityVO getDetail(Long id) {
        CommunityVO vo = communityMapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCommunity(CommunityReq req) {
        checkCodeUnique(req.getCommunityCode());
        checkNameUnique(req.getName(), null);
        Community entity = MapstructUtils.convert(req, Community.class);
        entity.setId(null);
        entity.setStatus(StringUtils.isBlank(req.getStatus())
            ? EnableStatus.ENABLED.name() : parseStatus(req.getStatus()).name());
        communityMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCommunity(CommunityReq req) {
        Community existing = communityMapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        checkNameUnique(req.getName(), req.getId());
        Community entity = MapstructUtils.convert(req, Community.class);
        entity.setId(req.getId());
        // 社区编号创建后不可修改，忽略修改请求中的编号
        entity.setCommunityCode(null);
        if (StringUtils.isNotBlank(req.getStatus())) {
            entity.setStatus(parseStatus(req.getStatus()).name());
        } else {
            entity.setStatus(null);
        }
        communityMapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, String status) {
        Community existing = communityMapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        communityMapper.update(null, Wrappers.<Community>lambdaUpdate()
            .set(Community::getStatus, parseStatus(status).name())
            .eq(Community::getId, id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCommunity(Long id) {
        Community existing = communityMapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        Long accountCount = accountMapper.selectCount(Wrappers.<Account>lambdaQuery()
            .eq(Account::getCommunityId, id));
        if (accountCount != null && accountCount > 0) {
            throw ErrorCode.COMMUNITY_IN_USE.exception();
        }
        assertCommunityNoBizData(id);
        communityMapper.deleteById(id);
    }

    /**
     * 校验社区下无课程、场地、班期等业务数据。
     *
     * @param id 社区主键
     */
    private void assertCommunityNoBizData(Long id) {
        Long courseCount = courseMapper.selectCount(Wrappers.<Course>lambdaQuery()
            .eq(Course::getCommunityId, id));
        if (courseCount != null && courseCount > 0) {
            throw ErrorCode.COMMUNITY_HAS_BIZ_DATA.exception();
        }
        Long roomCount = roomMapper.selectCount(Wrappers.<Room>lambdaQuery()
            .eq(Room::getCommunityId, id));
        if (roomCount != null && roomCount > 0) {
            throw ErrorCode.COMMUNITY_HAS_BIZ_DATA.exception();
        }
        Long termCount = classTermMapper.selectCount(Wrappers.<ClassTerm>lambdaQuery()
            .eq(ClassTerm::getCommunityId, id));
        if (termCount != null && termCount > 0) {
            throw ErrorCode.COMMUNITY_HAS_BIZ_DATA.exception();
        }
    }

    @Override
    public List<CommunityVO> listEnabled() {
        return communityMapper.selectVoList(Wrappers.<Community>lambdaQuery()
            .eq(Community::getStatus, EnableStatus.ENABLED.name())
            .orderByDesc(Community::getId));
    }

    /**
     * 校验社区编号唯一。
     *
     * @param communityCode 社区编号
     */
    private void checkCodeUnique(String communityCode) {
        Long count = communityMapper.selectCount(Wrappers.<Community>lambdaQuery()
            .eq(Community::getCommunityCode, communityCode));
        if (count != null && count > 0) {
            throw ErrorCode.COMMUNITY_CODE_EXISTS.exception();
        }
    }

    /**
     * 校验社区名称唯一。
     *
     * @param name      社区名称
     * @param excludeId 排除的主键（修改时传自身）
     */
    private void checkNameUnique(String name, Long excludeId) {
        Long count = communityMapper.selectCount(Wrappers.<Community>lambdaQuery()
            .eq(Community::getName, name)
            .ne(excludeId != null, Community::getId, excludeId));
        if (count != null && count > 0) {
            throw ErrorCode.COMMUNITY_NAME_EXISTS.exception();
        }
    }

    /**
     * 解析社区状态。
     *
     * @param status 状态码值
     * @return 状态枚举
     */
    private EnableStatus parseStatus(String status) {
        try {
            return EnableStatus.valueOf(status);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
    }

}
