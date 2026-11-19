package com.tonghua.community.module.asset.service.impl;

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
import com.tonghua.community.module.asset.api.dto.AstFlowReq;
import com.tonghua.community.module.asset.api.dto.AstFlowVO;
import com.tonghua.community.module.asset.entity.AstFlow;
import com.tonghua.community.module.asset.mapper.AstFlowMapper;
import com.tonghua.community.module.asset.service.AstFlowService;

/**
 * 权益流水服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstFlowServiceImpl implements AstFlowService {

    private final AstFlowMapper mapper;

    @Override
    public PageResult<AstFlowVO> page(AstFlowReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstFlow> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAssetId() != null, AstFlow::getAssetId, req.getAssetId());
        lqw.eq(req.getAccountId() != null, AstFlow::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getFlowType()), AstFlow::getFlowType, req.getFlowType());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), AstFlow::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, AstFlow::getBizId, req.getBizId());
        lqw.orderByDesc(AstFlow::getId);
        Page<AstFlowVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstFlowVO getDetail(Long id) {
        AstFlowVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
