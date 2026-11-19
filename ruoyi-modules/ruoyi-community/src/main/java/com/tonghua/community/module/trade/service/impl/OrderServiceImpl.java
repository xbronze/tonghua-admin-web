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
import com.tonghua.community.module.trade.api.dto.OrderReq;
import com.tonghua.community.module.trade.api.dto.OrderVO;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import com.tonghua.community.module.trade.service.OrderService;

/**
 * 统一订单服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper mapper;

    @Override
    public PageResult<OrderVO> page(OrderReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Order> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, Order::getAccountId, req.getAccountId());
        lqw.eq(req.getCommunityId() != null, Order::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getOrderType()), Order::getOrderType, req.getOrderType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Order::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getOrderNo()), Order::getOrderNo, req.getOrderNo());
        lqw.orderByDesc(Order::getId);
        Page<OrderVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public OrderVO getDetail(Long id) {
        OrderVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
