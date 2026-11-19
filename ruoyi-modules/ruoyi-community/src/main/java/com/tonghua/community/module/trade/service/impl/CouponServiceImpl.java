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
import com.tonghua.community.module.trade.api.dto.CouponReq;
import com.tonghua.community.module.trade.api.dto.CouponVO;
import com.tonghua.community.module.trade.entity.Coupon;
import com.tonghua.community.module.trade.mapper.CouponMapper;
import com.tonghua.community.module.trade.service.CouponService;

/**
 * 用户券服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper mapper;

    @Override
    public PageResult<CouponVO> page(CouponReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Coupon> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getTemplateId() != null, Coupon::getTemplateId, req.getTemplateId());
        lqw.eq(req.getAccountId() != null, Coupon::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Coupon::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getCouponNo()), Coupon::getCouponNo, req.getCouponNo());
        lqw.orderByDesc(Coupon::getId);
        Page<CouponVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CouponVO getDetail(Long id) {
        CouponVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
