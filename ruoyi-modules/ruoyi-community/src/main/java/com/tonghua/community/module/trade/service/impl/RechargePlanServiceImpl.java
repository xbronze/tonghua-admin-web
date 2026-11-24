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
import com.tonghua.community.module.trade.api.dto.RechargePlanReq;
import com.tonghua.community.module.trade.api.dto.RechargePlanVO;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.entity.RechargePlan;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import com.tonghua.community.module.trade.mapper.RechargePlanMapper;
import com.tonghua.community.module.trade.service.RechargePlanService;

/**
 * 充值档位服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class RechargePlanServiceImpl implements RechargePlanService {

    private final RechargePlanMapper mapper;
    private final OrderMapper orderMapper;

    @Override
    public PageResult<RechargePlanVO> page(RechargePlanReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<RechargePlan> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), RechargePlan::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), RechargePlan::getName, req.getName());
        lqw.orderByAsc(RechargePlan::getSortNo);
        lqw.orderByDesc(RechargePlan::getId);
        Page<RechargePlanVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public RechargePlanVO getDetail(Long id) {
        RechargePlanVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(RechargePlanReq req) {
        RechargePlan entity = MapstructUtils.convert(req, RechargePlan.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(RechargePlanReq req) {
        RechargePlan existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        RechargePlan entity = MapstructUtils.convert(req, RechargePlan.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        RechargePlan existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertPlanUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验充值套餐无下游订单，已产生订单的套餐禁止删除。
     *
     * @param id 套餐主键
     */
    private void assertPlanUnused(Long id) {
        Long orderCount = orderMapper.selectCount(Wrappers.<Order>lambdaQuery()
            .eq(Order::getOrderType, "RECHARGE")
            .eq(Order::getBizId, id));
        if (orderCount != null && orderCount > 0) {
            throw ErrorCode.RECHARGE_PLAN_IN_USE.exception();
        }
    }

}
