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
import com.tonghua.community.module.trade.api.dto.DistributorReq;
import com.tonghua.community.module.trade.api.dto.DistributorVO;
import com.tonghua.community.module.trade.entity.Distributor;
import com.tonghua.community.module.trade.mapper.DistributorMapper;
import com.tonghua.community.module.trade.service.DistributorService;

/**
 * 分销员服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class DistributorServiceImpl implements DistributorService {

    private final DistributorMapper mapper;

    @Override
    public PageResult<DistributorVO> page(DistributorReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Distributor> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, Distributor::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Distributor::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getRealName()), Distributor::getRealName, req.getRealName());
        lqw.like(StringUtils.isNotBlank(req.getPhone()), Distributor::getPhone, req.getPhone());
        lqw.orderByDesc(Distributor::getId);
        Page<DistributorVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public DistributorVO getDetail(Long id) {
        DistributorVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
