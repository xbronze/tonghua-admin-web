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
import com.tonghua.community.module.trade.api.dto.WithdrawApplyReq;
import com.tonghua.community.module.trade.api.dto.WithdrawApplyVO;
import com.tonghua.community.module.trade.entity.WithdrawApply;
import com.tonghua.community.module.trade.mapper.WithdrawApplyMapper;
import com.tonghua.community.module.trade.service.WithdrawApplyService;

/**
 * 提现申请服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class WithdrawApplyServiceImpl implements WithdrawApplyService {

    private final WithdrawApplyMapper mapper;

    @Override
    public PageResult<WithdrawApplyVO> page(WithdrawApplyReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<WithdrawApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getDistributorId() != null, WithdrawApply::getDistributorId, req.getDistributorId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), WithdrawApply::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getApplyNo()), WithdrawApply::getApplyNo, req.getApplyNo());
        lqw.orderByDesc(WithdrawApply::getId);
        Page<WithdrawApplyVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public WithdrawApplyVO getDetail(Long id) {
        WithdrawApplyVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
