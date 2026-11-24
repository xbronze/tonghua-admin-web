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
import com.tonghua.community.module.catalog.entity.CourseCard;
import com.tonghua.community.module.catalog.mapper.CourseCardMapper;
import com.tonghua.community.module.trade.api.dto.AssetProductReq;
import com.tonghua.community.module.trade.api.dto.AssetProductVO;
import com.tonghua.community.module.trade.entity.AssetProduct;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.mapper.AssetProductMapper;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import com.tonghua.community.module.trade.service.AssetProductService;

import java.util.List;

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
    private final CourseCardMapper courseCardMapper;
    private final OrderMapper orderMapper;

    @Override
    public PageResult<AssetProductVO> page(AssetProductReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AssetProduct> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getCommunityId() != null, AssetProduct::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getAssetType()), AssetProduct::getAssetType, req.getAssetType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), AssetProduct::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getName()), AssetProduct::getName, req.getName());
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
        assertProductUnused(id);
        mapper.deleteById(id);
    }

    /**
     * 校验卡种商品无下游引用：课程卡配置、权益类订单任一关联均禁止删除。
     *
     * @param id 商品主键
     */
    private void assertProductUnused(Long id) {
        Long cardCount = courseCardMapper.selectCount(Wrappers.<CourseCard>lambdaQuery()
            .eq(CourseCard::getProductId, id));
        if (cardCount != null && cardCount > 0) {
            throw ErrorCode.ASSET_PRODUCT_IN_USE.exception();
        }
        Long orderCount = orderMapper.selectCount(Wrappers.<Order>lambdaQuery()
            .in(Order::getOrderType, List.of(TYPE_CARD, TYPE_MONTHLY, TYPE_SINGLE))
            .eq(Order::getBizId, id));
        if (orderCount != null && orderCount > 0) {
            throw ErrorCode.ASSET_PRODUCT_IN_USE.exception();
        }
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
            // 单次课只含一次权益，总次数恒为 1，且不支持每日上限
            req.setTotalQty(1);
            req.setDailyLimit(null);
        } else if (TYPE_MONTHLY.equals(type)) {
            // 通兑月卡在有效期内不限总次数，仅限制每日上限
            req.setTotalQty(0);
            if (req.getDailyLimit() == null || req.getDailyLimit() <= 0) {
                throw ErrorCode.ASSET_PRODUCT_INVALID.exception("通兑月卡必须设置每日上限（> 0）");
            }
        } else if (TYPE_CARD.equals(type)) {
            if (req.getTotalQty() == null || req.getTotalQty() <= 0) {
                throw ErrorCode.ASSET_PRODUCT_INVALID.exception("次卡总次数必须大于 0");
            }
            req.setDailyLimit(null);
        } else {
            throw ErrorCode.ASSET_PRODUCT_INVALID.exception("不支持的商品类型：" + type);
        }
        if (req.getValidDays() == null || req.getValidDays() < 0) {
            throw ErrorCode.ASSET_PRODUCT_INVALID.exception("有效天数不能小于 0");
        }
        if (StringUtils.isBlank(req.getStatus())) {
            req.setStatus("ON_SALE");
        }
    }

}
