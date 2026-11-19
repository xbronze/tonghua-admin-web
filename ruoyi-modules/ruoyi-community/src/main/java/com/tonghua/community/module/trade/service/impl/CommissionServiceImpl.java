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
import com.tonghua.community.module.trade.api.dto.CommissionReq;
import com.tonghua.community.module.trade.api.dto.CommissionVO;
import com.tonghua.community.module.trade.entity.Commission;
import com.tonghua.community.module.trade.mapper.CommissionMapper;
import com.tonghua.community.module.trade.service.CommissionService;

/**
 * 佣金服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CommissionServiceImpl implements CommissionService {

    private final CommissionMapper mapper;

    @Override
    public PageResult<CommissionVO> page(CommissionReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Commission> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getOrderId() != null, Commission::getOrderId, req.getOrderId());
        lqw.like(StringUtils.isNotBlank(req.getOrderNo()), Commission::getOrderNo, req.getOrderNo());
        lqw.eq(req.getDistributorId() != null, Commission::getDistributorId, req.getDistributorId());
        lqw.eq(req.getBuyerId() != null, Commission::getBuyerId, req.getBuyerId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Commission::getStatus, req.getStatus());
        lqw.orderByDesc(Commission::getId);
        Page<CommissionVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CommissionVO getDetail(Long id) {
        CommissionVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
