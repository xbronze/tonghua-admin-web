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
import com.tonghua.community.module.trade.api.dto.PaymentRecordReq;
import com.tonghua.community.module.trade.api.dto.PaymentRecordVO;
import com.tonghua.community.module.trade.entity.PaymentRecord;
import com.tonghua.community.module.trade.mapper.PaymentRecordMapper;
import com.tonghua.community.module.trade.service.PaymentRecordService;

/**
 * 支付单服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class PaymentRecordServiceImpl implements PaymentRecordService {

    private final PaymentRecordMapper mapper;

    @Override
    public PageResult<PaymentRecordVO> page(PaymentRecordReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<PaymentRecord> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getOrderId() != null, PaymentRecord::getOrderId, req.getOrderId());
        lqw.like(StringUtils.isNotBlank(req.getOrderNo()), PaymentRecord::getOrderNo, req.getOrderNo());
        lqw.eq(req.getAccountId() != null, PaymentRecord::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), PaymentRecord::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getOutTradeNo()), PaymentRecord::getOutTradeNo, req.getOutTradeNo());
        lqw.orderByDesc(PaymentRecord::getId);
        Page<PaymentRecordVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public PaymentRecordVO getDetail(Long id) {
        PaymentRecordVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
