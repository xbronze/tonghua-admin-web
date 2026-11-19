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
import com.tonghua.community.module.trade.api.dto.GroupbuyOrderReq;
import com.tonghua.community.module.trade.api.dto.GroupbuyOrderVO;
import com.tonghua.community.module.trade.entity.GroupbuyOrder;
import com.tonghua.community.module.trade.mapper.GroupbuyOrderMapper;
import com.tonghua.community.module.trade.service.GroupbuyOrderService;

/**
 * 团购订单服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class GroupbuyOrderServiceImpl implements GroupbuyOrderService {

    private final GroupbuyOrderMapper mapper;

    @Override
    public PageResult<GroupbuyOrderVO> page(GroupbuyOrderReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<GroupbuyOrder> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, GroupbuyOrder::getAccountId, req.getAccountId());
        lqw.eq(req.getActivityId() != null, GroupbuyOrder::getActivityId, req.getActivityId());
        lqw.eq(req.getGroupId() != null, GroupbuyOrder::getGroupId, req.getGroupId());
        lqw.eq(StringUtils.isNotBlank(req.getMode()), GroupbuyOrder::getMode, req.getMode());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), GroupbuyOrder::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getOrderNo()), GroupbuyOrder::getOrderNo, req.getOrderNo());
        lqw.orderByDesc(GroupbuyOrder::getId);
        Page<GroupbuyOrderVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public GroupbuyOrderVO getDetail(Long id) {
        GroupbuyOrderVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
