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
import com.tonghua.community.module.trade.api.dto.OrderRefundReq;
import com.tonghua.community.module.trade.api.dto.OrderRefundVO;
import com.tonghua.community.module.trade.entity.OrderRefund;
import com.tonghua.community.module.trade.mapper.OrderRefundMapper;
import com.tonghua.community.module.trade.service.OrderRefundService;

/**
 * 退款单服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class OrderRefundServiceImpl implements OrderRefundService {

    private final OrderRefundMapper mapper;

    @Override
    public PageResult<OrderRefundVO> page(OrderRefundReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<OrderRefund> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getOrderId() != null, OrderRefund::getOrderId, req.getOrderId());
        lqw.like(StringUtils.isNotBlank(req.getOrderNo()), OrderRefund::getOrderNo, req.getOrderNo());
        lqw.eq(req.getAccountId() != null, OrderRefund::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), OrderRefund::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getRefundNo()), OrderRefund::getRefundNo, req.getRefundNo());
        lqw.orderByDesc(OrderRefund::getId);
        Page<OrderRefundVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public OrderRefundVO getDetail(Long id) {
        OrderRefundVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
