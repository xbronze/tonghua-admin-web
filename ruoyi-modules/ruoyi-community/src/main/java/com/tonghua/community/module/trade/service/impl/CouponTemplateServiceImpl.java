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
import com.tonghua.community.module.trade.api.dto.CouponTemplateReq;
import com.tonghua.community.module.trade.api.dto.CouponTemplateVO;
import com.tonghua.community.module.trade.entity.CouponTemplate;
import com.tonghua.community.module.trade.mapper.CouponTemplateMapper;
import com.tonghua.community.module.trade.service.CouponTemplateService;

/**
 * 券模板服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CouponTemplateServiceImpl implements CouponTemplateService {

    private final CouponTemplateMapper mapper;

    @Override
    public PageResult<CouponTemplateVO> page(CouponTemplateReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<CouponTemplate> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(req.getCouponType()), CouponTemplate::getCouponType, req.getCouponType());
        lqw.eq(StringUtils.isNotBlank(req.getApplyScope()), CouponTemplate::getApplyScope, req.getApplyScope());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), CouponTemplate::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), CouponTemplate::getName, req.getName());
        lqw.orderByDesc(CouponTemplate::getId);
        Page<CouponTemplateVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CouponTemplateVO getDetail(Long id) {
        CouponTemplateVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CouponTemplateReq req) {
        CouponTemplate entity = MapstructUtils.convert(req, CouponTemplate.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CouponTemplateReq req) {
        CouponTemplate existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        CouponTemplate entity = MapstructUtils.convert(req, CouponTemplate.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CouponTemplate existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        mapper.deleteById(id);
    }

}
