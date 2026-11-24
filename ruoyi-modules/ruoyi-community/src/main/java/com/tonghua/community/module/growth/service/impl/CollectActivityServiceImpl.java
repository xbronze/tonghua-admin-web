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
import com.tonghua.community.module.growth.api.dto.CollectActivityReq;
import com.tonghua.community.module.growth.api.dto.CollectActivityVO;
import com.tonghua.community.module.growth.entity.CollectActivity;
import com.tonghua.community.module.growth.entity.CollectSubmit;
import com.tonghua.community.module.growth.mapper.CollectActivityMapper;
import com.tonghua.community.module.growth.mapper.CollectSubmitMapper;
import com.tonghua.community.module.growth.service.CollectActivityService;

/**
 * 需求采集活动服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CollectActivityServiceImpl implements CollectActivityService {

    private final CollectActivityMapper mapper;
    private final CollectSubmitMapper collectSubmitMapper;

    @Override
    public PageResult<CollectActivityVO> page(CollectActivityReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<CollectActivity> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, CollectActivity::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getCollectType()), CollectActivity::getCollectType, req.getCollectType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), CollectActivity::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getTitle()), CollectActivity::getTitle, req.getTitle());
        lqw.orderByDesc(CollectActivity::getId);
        Page<CollectActivityVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CollectActivityVO getDetail(Long id) {
        CollectActivityVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(CollectActivityReq req) {
        CollectActivity entity = MapstructUtils.convert(req, CollectActivity.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(CollectActivityReq req) {
        CollectActivity existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        CollectActivity entity = MapstructUtils.convert(req, CollectActivity.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CollectActivity existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        assertActivityUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验采集活动无提交记录，已有提交的活动禁止删除。
     *
     * @param id 活动主键
     */
    private void assertActivityUnused(Long id) {
        Long submitCount = collectSubmitMapper.selectCount(Wrappers.<CollectSubmit>lambdaQuery()
            .eq(CollectSubmit::getActivityId, id));
        if (submitCount != null && submitCount > 0) {
            throw ErrorCode.COLLECT_HAS_SUBMIT.exception();
        }
    }

}
