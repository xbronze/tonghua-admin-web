package com.tonghua.community.module.catalog.service.impl;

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
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyReq;
import com.tonghua.community.module.catalog.api.dto.RescheduleApplyVO;
import com.tonghua.community.module.catalog.entity.RescheduleApply;
import com.tonghua.community.module.catalog.mapper.RescheduleApplyMapper;
import com.tonghua.community.module.catalog.service.RescheduleApplyService;

/**
 * 调课申请服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class RescheduleApplyServiceImpl implements RescheduleApplyService {

    private final RescheduleApplyMapper mapper;

    @Override
    public PageResult<RescheduleApplyVO> page(RescheduleApplyReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<RescheduleApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getSessionId() != null, RescheduleApply::getSessionId, req.getSessionId());
        lqw.eq(req.getTeacherId() != null, RescheduleApply::getTeacherId, req.getTeacherId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), RescheduleApply::getStatus, req.getStatus());
        lqw.orderByDesc(RescheduleApply::getId);
        Page<RescheduleApplyVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public RescheduleApplyVO getDetail(Long id) {
        RescheduleApplyVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
