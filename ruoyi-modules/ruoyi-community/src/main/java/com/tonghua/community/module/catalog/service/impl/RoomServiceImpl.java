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
import com.tonghua.community.module.catalog.api.dto.RoomReq;
import com.tonghua.community.module.catalog.api.dto.RoomVO;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.entity.CourseSession;
import com.tonghua.community.module.catalog.entity.Room;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.catalog.mapper.CourseSessionMapper;
import com.tonghua.community.module.catalog.mapper.RoomMapper;
import com.tonghua.community.module.catalog.service.RoomService;

/**
 * 场地服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private static final String STATUS_ENABLED = "ENABLED";
    private static final String STATUS_DISABLED = "DISABLED";

    private final RoomMapper mapper;
    private final CourseSessionMapper sessionMapper;
    private final ClassTermMapper termMapper;

    @Override
    public PageResult<RoomVO> page(RoomReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Room> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, Room::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Room::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), Room::getName, req.getName());
        lqw.orderByDesc(Room::getId);
        Page<RoomVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public RoomVO getDetail(Long id) {
        RoomVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RoomReq req) {
        Room entity = MapstructUtils.convert(req, Room.class);
        entity.setId(null);
        normalize(entity);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RoomReq req) {
        Room existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        Room entity = MapstructUtils.convert(req, Room.class);
        entity.setId(req.getId());
        normalize(entity);
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Room existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertRoomUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验场地未被引用：班期、课次任一占用均禁止删除。
     *
     * @param id 场地主键
     */
    private void assertRoomUnused(Long id) {
        Long termCount = termMapper.selectCount(Wrappers.<ClassTerm>lambdaQuery()
            .eq(ClassTerm::getRoomId, id));
        if (termCount != null && termCount > 0) {
            throw ErrorCode.ROOM_IN_USE.exception();
        }
        Long sessionCount = sessionMapper.selectCount(Wrappers.<CourseSession>lambdaQuery()
            .eq(CourseSession::getRoomId, id));
        if (sessionCount != null && sessionCount > 0) {
            throw ErrorCode.ROOM_IN_USE.exception();
        }
    }

    /**
     * 归一化场地状态。
     *
     * @param entity 场地实体
     */
    private void normalize(Room entity) {
        if (StringUtils.isBlank(entity.getStatus())) {
            entity.setStatus(STATUS_ENABLED);
        }
        if (!STATUS_ENABLED.equals(entity.getStatus()) && !STATUS_DISABLED.equals(entity.getStatus())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
    }

}
