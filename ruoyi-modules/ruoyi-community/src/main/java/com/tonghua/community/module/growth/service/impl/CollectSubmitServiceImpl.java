package com.tonghua.community.module.growth.service.impl;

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
import com.tonghua.community.module.growth.api.dto.CollectSubmitReq;
import com.tonghua.community.module.growth.api.dto.CollectSubmitVO;
import com.tonghua.community.module.growth.entity.CollectSubmit;
import com.tonghua.community.module.growth.mapper.CollectSubmitMapper;
import com.tonghua.community.module.growth.service.CollectSubmitService;

/**
 * 采集提交与回复服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CollectSubmitServiceImpl implements CollectSubmitService {

    private final CollectSubmitMapper mapper;

    @Override
    public PageResult<CollectSubmitVO> page(CollectSubmitReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<CollectSubmit> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getActivityId() != null, CollectSubmit::getActivityId, req.getActivityId());
        lqw.eq(req.getAccountId() != null, CollectSubmit::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getSubmitType()), CollectSubmit::getSubmitType, req.getSubmitType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), CollectSubmit::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getTitle()), CollectSubmit::getTitle, req.getTitle());
        lqw.orderByDesc(CollectSubmit::getId);
        Page<CollectSubmitVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CollectSubmitVO getDetail(Long id) {
        CollectSubmitVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
