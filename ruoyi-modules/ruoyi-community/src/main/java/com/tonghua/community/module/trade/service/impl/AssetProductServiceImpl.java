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
import com.tonghua.community.module.trade.api.dto.AssetProductReq;
import com.tonghua.community.module.trade.api.dto.AssetProductVO;
import com.tonghua.community.module.trade.entity.AssetProduct;
import com.tonghua.community.module.trade.mapper.AssetProductMapper;
import com.tonghua.community.module.trade.service.AssetProductService;

/**
 * 卡种商品服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AssetProductServiceImpl implements AssetProductService {

    private final AssetProductMapper mapper;

    @Override
    public PageResult<AssetProductVO> page(AssetProductReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetProduct> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, AssetProduct::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getAssetType()), AssetProduct::getAssetType, req.getAssetType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), AssetProduct::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), AssetProduct::getName, req.getName());
        lqw.orderByAsc(AssetProduct::getSortNo);
        lqw.orderByDesc(AssetProduct::getId);
        Page<AssetProductVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AssetProductVO getDetail(Long id) {
        AssetProductVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(AssetProductReq req) {
        AssetProduct entity = MapstructUtils.convert(req, AssetProduct.class);
        entity.setId(null);
        mapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AssetProductReq req) {
        AssetProduct existing = mapper.selectById(req.getId());
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        AssetProduct entity = MapstructUtils.convert(req, AssetProduct.class);
        entity.setId(req.getId());
        mapper.updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        AssetProduct existing = mapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        mapper.deleteById(id);
    }

}
