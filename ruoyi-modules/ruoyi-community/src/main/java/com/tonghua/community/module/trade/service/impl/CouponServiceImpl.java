package com.tonghua.community.module.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.trade.api.dto.CouponReq;
import com.tonghua.community.module.trade.api.dto.CouponVO;
import com.tonghua.community.module.trade.entity.Coupon;
import com.tonghua.community.module.trade.entity.CouponTemplate;
import com.tonghua.community.module.trade.mapper.CouponMapper;
import com.tonghua.community.module.trade.mapper.CouponTemplateMapper;
import com.tonghua.community.module.trade.service.CouponService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 用户券服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private static final String COUPON_UNUSED = "UNUSED";
    private static final String COUPON_EXPIRED = "EXPIRED";
    private static final String SCOPE_ALL = "ALL";

    private final CouponMapper mapper;
    private final CouponTemplateMapper couponTemplateMapper;

    @Override
    public PageResult<CouponVO> page(CouponReq req, PageQuery pageQuery) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Coupon> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getTemplateId() != null, Coupon::getTemplateId, req.getTemplateId());
        lqw.eq(req.getAccountId() != null, Coupon::getAccountId, req.getAccountId());
        lqw.like(StringUtils.isNotBlank(req.getCouponNo()), Coupon::getCouponNo, req.getCouponNo());
        // 过期状态按 validTo 动态判断，不依赖定时任务改库
        String status = req.getStatus();
        if (COUPON_EXPIRED.equals(status)) {
            lqw.and(w -> w.eq(Coupon::getStatus, COUPON_EXPIRED)
                .or(o -> o.eq(Coupon::getStatus, COUPON_UNUSED).le(Coupon::getValidTo, now)));
        } else if (COUPON_UNUSED.equals(status)) {
            lqw.eq(Coupon::getStatus, COUPON_UNUSED)
                .and(w -> w.isNull(Coupon::getValidTo).or().gt(Coupon::getValidTo, now));
        } else {
            lqw.eq(StringUtils.isNotBlank(status), Coupon::getStatus, status);
        }
        lqw.orderByDesc(Coupon::getId);
        Page<CouponVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillTemplateInfo(page.getRecords(), now);
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public CouponVO getDetail(Long id) {
        CouponVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillTemplateInfo(List.of(vo), LocalDateTime.now());
        return vo;
    }

    /**
     * 填充券模板名称与适用范围，并把过期未使用的券标记为已过期。
     *
     * @param records 用户券列表
     * @param now     当前时间
     */
    private void fillTemplateInfo(List<CouponVO> records, LocalDateTime now) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> templateIds = records.stream()
            .map(CouponVO::getTemplateId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, CouponTemplate> templateMap = templateIds.isEmpty()
            ? Map.of()
            : couponTemplateMapper.selectBatchIds(templateIds).stream()
                .collect(Collectors.toMap(CouponTemplate::getId, Function.identity()));
        for (CouponVO vo : records) {
            CouponTemplate template = templateMap.get(vo.getTemplateId());
            if (template != null) {
                vo.setTemplateName(template.getName());
                vo.setApplyScope(StringUtils.isBlank(template.getApplyScope())
                    ? SCOPE_ALL : template.getApplyScope());
                vo.setGiftDesc(template.getGiftDesc());
            } else if (StringUtils.isBlank(vo.getApplyScope())) {
                vo.setApplyScope(SCOPE_ALL);
            }
            if (COUPON_UNUSED.equals(vo.getStatus()) && vo.getValidTo() != null
                && !vo.getValidTo().isAfter(now)) {
                vo.setStatus(COUPON_EXPIRED);
            }
        }
    }

}
