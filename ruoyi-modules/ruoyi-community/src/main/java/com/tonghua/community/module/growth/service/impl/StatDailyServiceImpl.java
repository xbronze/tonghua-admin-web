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
import com.tonghua.community.module.growth.api.dto.StatDailyReq;
import com.tonghua.community.module.growth.api.dto.StatDailyVO;
import com.tonghua.community.module.growth.entity.StatDaily;
import com.tonghua.community.module.growth.mapper.StatDailyMapper;
import com.tonghua.community.module.growth.service.StatDailyService;

/**
 * 经营日报服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class StatDailyServiceImpl implements StatDailyService {

    private final StatDailyMapper mapper;

    @Override
    public PageResult<StatDailyVO> page(StatDailyReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<StatDaily> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getStatDate() != null, StatDaily::getStatDate, req.getStatDate());
        lqw.eq(req.getCommunityId() != null, StatDaily::getCommunityId, req.getCommunityId());
        lqw.orderByDesc(StatDaily::getStatDate);
        Page<StatDailyVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public StatDailyVO getDetail(Long id) {
        StatDailyVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

}
