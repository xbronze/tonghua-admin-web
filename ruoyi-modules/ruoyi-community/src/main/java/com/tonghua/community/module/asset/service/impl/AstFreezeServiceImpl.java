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
import com.tonghua.community.module.asset.api.dto.AstFreezeReq;
import com.tonghua.community.module.asset.api.dto.AstFreezeVO;
import com.tonghua.community.module.asset.entity.AstFreeze;
import com.tonghua.community.module.asset.mapper.AstFreezeMapper;
import com.tonghua.community.module.asset.service.AstFreezeService;

/**
 * 权益冻结单服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstFreezeServiceImpl implements AstFreezeService {

    private final AstFreezeMapper mapper;

    @Override
    public PageResult<AstFreezeVO> page(AstFreezeReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstFreeze> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAssetId() != null, AstFreeze::getAssetId, req.getAssetId());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), AstFreeze::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, AstFreeze::getBizId, req.getBizId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), AstFreeze::getStatus, req.getStatus());
        lqw.orderByDesc(AstFreeze::getId);
        Page<AstFreezeVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstFreezeVO getDetail(Long id) {
        AstFreezeVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
