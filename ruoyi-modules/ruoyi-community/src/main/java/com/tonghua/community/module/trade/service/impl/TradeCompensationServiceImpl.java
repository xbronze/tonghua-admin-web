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
import com.tonghua.community.module.trade.api.dto.TradeCompensationReq;
import com.tonghua.community.module.trade.api.dto.TradeCompensationVO;
import com.tonghua.community.module.trade.entity.TradeCompensation;
import com.tonghua.community.module.trade.mapper.TradeCompensationMapper;
import com.tonghua.community.module.trade.service.TradeCompensationService;

/**
 * 交易补偿队列服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class TradeCompensationServiceImpl implements TradeCompensationService {

    private final TradeCompensationMapper mapper;

    @Override
    public PageResult<TradeCompensationVO> page(TradeCompensationReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<TradeCompensation> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(req.getBizNo()), TradeCompensation::getBizNo, req.getBizNo());
        lqw.eq(StringUtils.isNotBlank(req.getType()), TradeCompensation::getType, req.getType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), TradeCompensation::getStatus, req.getStatus());
        lqw.orderByDesc(TradeCompensation::getId);
        Page<TradeCompensationVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public TradeCompensationVO getDetail(Long id) {
        TradeCompensationVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
