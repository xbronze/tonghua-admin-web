package com.tonghua.community.module.asset.service.impl;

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
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowReq;
import com.tonghua.community.module.asset.api.dto.AstBalanceFlowVO;
import com.tonghua.community.module.asset.entity.AstBalanceFlow;
import com.tonghua.community.module.asset.mapper.AstBalanceFlowMapper;
import com.tonghua.community.module.asset.service.AstBalanceFlowService;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.mapper.OrderMapper;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 余额流水服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstBalanceFlowServiceImpl implements AstBalanceFlowService {

    private final AstBalanceFlowMapper mapper;
    private final AccountMapper accountMapper;
    private final OrderMapper orderMapper;

    @Override
    public PageResult<AstBalanceFlowVO> page(AstBalanceFlowReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstBalanceFlow> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, AstBalanceFlow::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getFlowType()), AstBalanceFlow::getFlowType, req.getFlowType());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), AstBalanceFlow::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, AstBalanceFlow::getBizId, req.getBizId());
        lqw.orderByDesc(AstBalanceFlow::getId);
        Page<AstBalanceFlowVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillDisplay(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstBalanceFlowVO getDetail(Long id) {
        AstBalanceFlowVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillDisplay(List.of(vo));
        return vo;
    }

    /**
     * 批量填充展示字段：账号姓名、关联业务单号。
     *
     * @param records 余额流水列表
     */
    private void fillDisplay(List<AstBalanceFlowVO> records) {
        Set<Long> accountIds = records.stream()
            .map(AstBalanceFlowVO::getAccountId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> accountMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Account::getRealName, (a, b) -> a));
        // MANUAL（后台调整）无关联单据，其余 bizType 的 bizId 均为订单 ID
        Set<Long> orderIds = records.stream()
            .filter(vo -> !"MANUAL".equals(vo.getBizType()))
            .map(AstBalanceFlowVO::getBizId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> orderMap = orderIds.isEmpty() ? Map.of()
            : orderMapper.selectByIds(orderIds).stream()
                .collect(Collectors.toMap(Order::getId, Order::getOrderNo, (a, b) -> a));
        for (AstBalanceFlowVO vo : records) {
            vo.setAccountName(accountMap.get(vo.getAccountId()));
            vo.setBizNo(vo.getBizId() == null ? null : orderMap.get(vo.getBizId()));
        }
    }

}
