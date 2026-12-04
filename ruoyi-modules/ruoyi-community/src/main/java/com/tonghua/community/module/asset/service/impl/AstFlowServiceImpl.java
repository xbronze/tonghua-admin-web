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
import com.tonghua.community.module.asset.api.dto.AstFlowReq;
import com.tonghua.community.module.asset.api.dto.AstFlowVO;
import com.tonghua.community.module.asset.entity.AstAccount;
import com.tonghua.community.module.asset.entity.AstFlow;
import com.tonghua.community.module.asset.mapper.AstAccountMapper;
import com.tonghua.community.module.asset.mapper.AstFlowMapper;
import com.tonghua.community.module.asset.service.AstFlowService;
import com.tonghua.community.module.booking.entity.Booking;
import com.tonghua.community.module.booking.mapper.BookingMapper;
import com.tonghua.community.module.trade.entity.Order;
import com.tonghua.community.module.trade.mapper.OrderMapper;
import org.dromara.system.api.UserService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 权益流水服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstFlowServiceImpl implements AstFlowService {

    private final AstFlowMapper mapper;
    private final AstAccountMapper accountAssetMapper;
    private final AccountMapper accountMapper;
    private final BookingMapper bookingMapper;
    private final OrderMapper orderMapper;
    private final UserService userService;

    @Override
    public PageResult<AstFlowVO> page(AstFlowReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstFlow> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAssetId() != null, AstFlow::getAssetId, req.getAssetId());
        lqw.eq(req.getAccountId() != null, AstFlow::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getFlowType()), AstFlow::getFlowType, req.getFlowType());
        lqw.eq(StringUtils.isNotBlank(req.getBizType()), AstFlow::getBizType, req.getBizType());
        lqw.eq(req.getBizId() != null, AstFlow::getBizId, req.getBizId());
        lqw.orderByDesc(AstFlow::getId);
        Page<AstFlowVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillDisplay(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstFlowVO getDetail(Long id) {
        AstFlowVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillDisplay(List.of(vo));
        return vo;
    }

    /**
     * 批量填充展示字段：账号姓名、权益卡类型与名称。
     *
     * @param records 权益流水列表
     */
    private void fillDisplay(List<AstFlowVO> records) {
        Set<Long> assetIds = records.stream()
            .map(AstFlowVO::getAssetId).filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> accountIds = records.stream()
            .map(AstFlowVO::getAccountId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, AstAccount> assetMap = assetIds.isEmpty() ? Map.of()
            : accountAssetMapper.selectByIds(assetIds).stream()
                .collect(Collectors.toMap(AstAccount::getId, Function.identity(), (a, b) -> a));
        Map<Long, Account> accountMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Function.identity(), (a, b) -> a));
        Set<Long> operatorIds = records.stream()
            .map(AstFlowVO::getOperatorId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> operatorNickMap = operatorIds.isEmpty() ? Map.of()
            : userService.selectUserNicksByIds(operatorIds);
        for (AstFlowVO vo : records) {
            AstAccount asset = assetMap.get(vo.getAssetId());
            if (asset != null) {
                vo.setAssetType(asset.getAssetType());
                vo.setAssetProductName(asset.getProductName());
            }
            Account account = accountMap.get(vo.getAccountId());
            if (account != null) {
                vo.setAccountName(account.getRealName());
            }
            vo.setBizNo(resolveBizNo(vo));
            if (vo.getOperatorId() != null) {
                vo.setOperatorName(operatorNickMap.get(vo.getOperatorId()));
            } else {
                vo.setOperatorName("系统");
            }
        }
    }

    /**
     * 按业务类型解析关联业务单号。
     *
     * @param vo 流水视图对象
     * @return 业务单号，无对应单据返回 null
     */
    private String resolveBizNo(AstFlowVO vo) {
        Long bizId = vo.getBizId();
        if (bizId == null) {
            return null;
        }
        return switch (vo.getBizType()) {
            case "BOOKING" -> {
                Booking booking = bookingMapper.selectById(bizId);
                yield booking == null ? null : booking.getBookingNo();
            }
            case "RECHARGE" -> {
                Order order = orderMapper.selectById(bizId);
                yield order == null ? null : order.getOrderNo();
            }
            // ORDER（购卡发放）与 MANUAL（后台调整）的 bizId 均为空，无关联单据
            default -> null;
        };
    }

}
