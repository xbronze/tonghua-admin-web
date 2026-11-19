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
import com.tonghua.community.module.trade.api.dto.GroupbuyGroupReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyGroupVO;
import com.tonghua.community.module.trade.entity.GroupbuyGroup;
import com.tonghua.community.module.trade.mapper.GroupbuyGroupMapper;
import com.tonghua.community.module.trade.service.GroupbuyGroupService;

/**
 * 拼团实例服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class GroupbuyGroupServiceImpl implements GroupbuyGroupService {

    private final GroupbuyGroupMapper mapper;

    @Override
    public PageResult<GroupbuyGroupVO> page(GroupbuyGroupReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<GroupbuyGroup> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getActivityId() != null, GroupbuyGroup::getActivityId, req.getActivityId());
        lqw.eq(req.getLeaderAccountId() != null, GroupbuyGroup::getLeaderAccountId, req.getLeaderAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), GroupbuyGroup::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getGroupNo()), GroupbuyGroup::getGroupNo, req.getGroupNo());
        lqw.orderByDesc(GroupbuyGroup::getId);
        Page<GroupbuyGroupVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public GroupbuyGroupVO getDetail(Long id) {
        GroupbuyGroupVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
