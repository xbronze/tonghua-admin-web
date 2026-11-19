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
import com.tonghua.community.module.trade.api.dto.DistRelationReq;
import com.tonghua.community.module.trade.api.dto.DistRelationVO;
import com.tonghua.community.module.trade.entity.DistRelation;
import com.tonghua.community.module.trade.mapper.DistRelationMapper;
import com.tonghua.community.module.trade.service.DistRelationService;

/**
 * 分销关系服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class DistRelationServiceImpl implements DistRelationService {

    private final DistRelationMapper mapper;

    @Override
    public PageResult<DistRelationVO> page(DistRelationReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<DistRelation> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getBuyerId() != null, DistRelation::getBuyerId, req.getBuyerId());
        lqw.eq(req.getDistributorId() != null, DistRelation::getDistributorId, req.getDistributorId());
        lqw.like(StringUtils.isNotBlank(req.getBindOrderNo()), DistRelation::getBindOrderNo, req.getBindOrderNo());
        lqw.orderByDesc(DistRelation::getId);
        Page<DistRelationVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public DistRelationVO getDetail(Long id) {
        DistRelationVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
