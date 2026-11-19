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
import com.tonghua.community.module.asset.api.dto.AstMonthlyUsageReq;
import com.tonghua.community.module.asset.api.dto.AstMonthlyUsageVO;
import com.tonghua.community.module.asset.entity.AstMonthlyUsage;
import com.tonghua.community.module.asset.mapper.AstMonthlyUsageMapper;
import com.tonghua.community.module.asset.service.AstMonthlyUsageService;

/**
 * 月卡日用量服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstMonthlyUsageServiceImpl implements AstMonthlyUsageService {

    private final AstMonthlyUsageMapper mapper;

    @Override
    public PageResult<AstMonthlyUsageVO> page(AstMonthlyUsageReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstMonthlyUsage> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAssetId() != null, AstMonthlyUsage::getAssetId, req.getAssetId());
        lqw.eq(req.getSessionDate() != null, AstMonthlyUsage::getSessionDate, req.getSessionDate());
        lqw.orderByDesc(AstMonthlyUsage::getId);
        Page<AstMonthlyUsageVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstMonthlyUsageVO getDetail(Long id) {
        AstMonthlyUsageVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
