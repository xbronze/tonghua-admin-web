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
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.catalog.entity.ClassTerm;
import com.tonghua.community.module.catalog.mapper.ClassTermMapper;
import com.tonghua.community.module.trade.api.dto.OrderReq;
import com.tonghua.community.module.trade.api.dto.OrderVO;
import com.tonghua.community.module.trade.entity.GroupbuyActivity;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.mapper.GroupbuyActivityMapper;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import com.tonghua.community.module.trade.service.OrderService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 统一订单服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper mapper;
    private final AccountMapper accountMapper;
    private final ClassTermMapper termMapper;
    private final GroupbuyActivityMapper groupbuyActivityMapper;
    private final com.tonghua.community.module.trade.mapper.AssetProductMapper productMapper;
    private final com.tonghua.community.module.trade.mapper.RechargePlanMapper rechargePlanMapper;

    @Override
    public PageResult<OrderVO> page(OrderReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<Order> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, Order::getAccountId, req.getAccountId());
        lqw.eq(req.getCommunityId() != null, Order::getCommunityId, req.getCommunityId());
        lqw.eq(StringUtils.isNotBlank(req.getOrderType()), Order::getOrderType, req.getOrderType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), Order::getStatus, req.getStatus());
        lqw.like(StringUtils.isNotBlank(req.getOrderNo()), Order::getOrderNo, req.getOrderNo());
        lqw.orderByDesc(Order::getId);
        Page<OrderVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillDisplay(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public OrderVO getDetail(Long id) {
        OrderVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillDisplay(List.of(vo));
        return vo;
    }

    /**
     * 填充列表展示字段：账号姓名、商品/班期/档位/活动名称。
     *
     * @param records 订单列表
     */
    private void fillDisplay(List<OrderVO> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        Set<Long> accountIds = records.stream()
            .map(OrderVO::getAccountId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, Account> accountMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Function.identity(), (a, b) -> a));
        for (OrderVO vo : records) {
            Account account = accountMap.get(vo.getAccountId());
            if (account != null) {
                vo.setAccountName(account.getRealName());
            }
            vo.setProductName(resolveProductName(vo));
        }
    }

    /**
     * 按订单类型解析业务对象名称。
     *
     * @param vo 订单视图对象
     * @return 名称，解析失败返回 null
     */
    private String resolveProductName(OrderVO vo) {
        Long bizId = vo.getTermId() != null && "TERM".equals(vo.getOrderType())
            ? vo.getTermId() : vo.getBizId();
        if (bizId == null) {
            return null;
        }
        return switch (vo.getOrderType()) {
            case "CARD", "MONTHLY", "SINGLE" -> {
                var product = productMapper.selectById(bizId);
                yield product == null ? null : product.getName();
            }
            case "RECHARGE" -> {
                var plan = rechargePlanMapper.selectById(bizId);
                yield plan == null ? null : plan.getName();
            }
            case "TERM" -> {
                ClassTerm term = termMapper.selectById(bizId);
                yield term == null ? null : term.getName();
            }
            case "GROUPBUY" -> {
                GroupbuyActivity activity = groupbuyActivityMapper.selectById(bizId);
                yield activity == null ? null : activity.getName();
            }
            default -> null;
        };
    }

}
