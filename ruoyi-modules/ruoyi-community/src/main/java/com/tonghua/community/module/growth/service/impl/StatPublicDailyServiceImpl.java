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
import com.tonghua.community.module.growth.api.dto.StatPublicDailyReq;
import com.tonghua.community.module.growth.api.dto.StatPublicDailyVO;
import com.tonghua.community.module.growth.entity.StatPublicDaily;
import com.tonghua.community.module.growth.mapper.StatPublicDailyMapper;
import com.tonghua.community.module.growth.service.StatPublicDailyService;

/**
 * 公益服务日报服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class StatPublicDailyServiceImpl implements StatPublicDailyService {

    private final StatPublicDailyMapper mapper;

    @Override
    public PageResult<StatPublicDailyVO> page(StatPublicDailyReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<StatPublicDaily> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getStatDate() != null, StatPublicDaily::getStatDate, req.getStatDate());
        lqw.eq(req.getCommunityId() != null, StatPublicDaily::getCommunityId, req.getCommunityId());
        lqw.orderByDesc(StatPublicDaily::getStatDate);
        Page<StatPublicDailyVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public StatPublicDailyVO getDetail(Long id) {
        StatPublicDailyVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(StatPublicDailyReq req) {
        StatPublicDaily entity = MapstructUtils.convert(req, StatPublicDaily.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(StatPublicDailyReq req) {
        StatPublicDaily existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        StatPublicDaily entity = MapstructUtils.convert(req, StatPublicDaily.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        StatPublicDaily existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        mapper.deleteById(id);
    }

}
