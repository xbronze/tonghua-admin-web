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

    private static final String TYPE_CARD = "CARD";
    private static final String TYPE_MONTHLY = "MONTHLY";
    private static final String TYPE_SINGLE = "SINGLE";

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
        validateProduct(req);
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
        validateProduct(req);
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

    /**
     * 校验卡种商品配置，落实「单次课 = 一次性权益」的类型约束：
     * <ul>
     *   <li>SINGLE：总次数必须为 1，且不允许设置每日上限；</li>
     *   <li>MONTHLY：必须设置每日上限（> 0）；</li>
     *   <li>CARD：总次数必须 > 0。</li>
     * </ul>
     *
     * @param req 商品请求
     */
    private void validateProduct(AssetProductReq req) {
        if (StringUtils.isBlank(req.getAssetType())) {
            throw ErrorCode.ASSET_PRODUCT_INVALID.exception("商品类型不能为空");
        }
        String type = req.getAssetType().toUpperCase();
        req.setAssetType(type);
        if (TYPE_SINGLE.equals(type)) {
            if (req.getTotalQty() == null || req.getTotalQty() != 1) {
                throw ErrorCode.ASSET_PRODUCT_INVALID.exception("单次课总次数必须为 1");
            }
            if (req.getDailyLimit() != null && req.getDailyLimit() > 0) {
                throw ErrorCode.ASSET_PRODUCT_INVALID.exception("单次课不支持设置每日上限");
            }
        } else if (TYPE_MONTHLY.equals(type)) {
            if (req.getDailyLimit() == null || req.getDailyLimit() <= 0) {
                throw ErrorCode.ASSET_PRODUCT_INVALID.exception("通兑月卡必须设置每日上限（> 0）");
            }
        } else if (TYPE_CARD.equals(type)) {
            if (req.getTotalQty() == null || req.getTotalQty() <= 0) {
                throw ErrorCode.ASSET_PRODUCT_INVALID.exception("次卡总次数必须大于 0");
            }
        } else {
            throw ErrorCode.ASSET_PRODUCT_INVALID.exception("不支持的商品类型：" + type);
        }
        if (req.getValidDays() == null || req.getValidDays() < 0) {
            throw ErrorCode.ASSET_PRODUCT_INVALID.exception("有效天数不能小于 0");
        }
    }

}
