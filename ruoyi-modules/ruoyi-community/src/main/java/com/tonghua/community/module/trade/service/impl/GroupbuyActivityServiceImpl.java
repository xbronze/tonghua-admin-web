package com.tonghua.community.module.trade.service.impl;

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
import com.tonghua.community.module.trade.api.dto.GroupbuyActivityReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyActivityVO;
import com.tonghua.community.module.trade.entity.GroupbuyActivity;
import com.tonghua.community.module.trade.entity.GroupbuyGroup;
import com.tonghua.community.module.trade.entity.GroupbuyOrder;
import com.tonghua.community.module.trade.mapper.GroupbuyActivityMapper;
import com.tonghua.community.module.trade.mapper.GroupbuyGroupMapper;
import com.tonghua.community.module.trade.mapper.GroupbuyOrderMapper;
import com.tonghua.community.module.trade.service.GroupbuyActivityService;

/**
 * 团购活动服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class GroupbuyActivityServiceImpl implements GroupbuyActivityService {

    private final GroupbuyActivityMapper mapper;
    private final GroupbuyGroupMapper groupMapper;
    private final GroupbuyOrderMapper groupbuyOrderMapper;

    @Override
    public PageResult<GroupbuyActivityVO> page(GroupbuyActivityReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<GroupbuyActivity> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, GroupbuyActivity::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getMode()), GroupbuyActivity::getMode, req.getMode());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), GroupbuyActivity::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), GroupbuyActivity::getName, req.getName());
        lqw.orderByDesc(GroupbuyActivity::getId);
        Page<GroupbuyActivityVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public GroupbuyActivityVO getDetail(Long id) {
        GroupbuyActivityVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(GroupbuyActivityReq req) {
        GroupbuyActivity entity = MapstructUtils.convert(req, GroupbuyActivity.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(GroupbuyActivityReq req) {
        GroupbuyActivity existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        GroupbuyActivity entity = MapstructUtils.convert(req, GroupbuyActivity.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        GroupbuyActivity existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertActivityUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验拼团活动无下游引用：拼团实例、拼团订单任一存在均禁止删除。
     *
     * @param id 活动主键
     */
    private void assertActivityUnused(Long id) {
        Long groupCount = groupMapper.selectCount(Wrappers.<GroupbuyGroup>lambdaQuery()
            .eq(GroupbuyGroup::getActivityId, id));
        if (groupCount != null && groupCount > 0) {
            throw ErrorCode.GROUPBUY_HAS_GROUP.exception();
        }
        Long orderCount = groupbuyOrderMapper.selectCount(Wrappers.<GroupbuyOrder>lambdaQuery()
            .eq(GroupbuyOrder::getActivityId, id));
        if (orderCount != null && orderCount > 0) {
            throw ErrorCode.GROUPBUY_HAS_GROUP.exception();
        }
    }

}
