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
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowReq;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowVO;
import com.tonghua.community.module.asset.entity.AstBalanceFlow;
import com.tonghua.community.module.asset.mapper.AstBalanceFlowMapper;
import com.tonghua.community.module.asset.service.AstBalanceFlowService;

/**
 * 余额流水服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstBalanceFlowServiceImpl implements AstBalanceFlowService {

    private final AstBalanceFlowMapper mapper;

    @Override
    public PageResult<AstBalanceFlowVO> page(AstBalanceFlowReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstBalanceFlow> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, AstBalanceFlow::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getFlowType()), AstBalanceFlow::getFlowType, req.getFlowType());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), AstBalanceFlow::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, AstBalanceFlow::getBizId, req.getBizId());
        lqw.orderByDesc(AstBalanceFlow::getId);
        Page<AstBalanceFlowVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstBalanceFlowVO getDetail(Long id) {
        AstBalanceFlowVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
