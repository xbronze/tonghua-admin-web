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
import com.tonghua.community.module.asset.api.dto.AstBalanceReq;
import com.tonghua.community.module.asset.api.dto.AstBalanceVO;
import com.tonghua.community.module.asset.entity.AstBalance;
import com.tonghua.community.module.asset.mapper.AstBalanceMapper;
import com.tonghua.community.module.asset.service.AstBalanceService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 账户余额服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstBalanceServiceImpl implements AstBalanceService {

    private final AstBalanceMapper mapper;
    private final AccountMapper accountMapper;

    @Override
    public PageResult<AstBalanceVO> page(AstBalanceReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstBalance> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, AstBalance::getAccountId, req.getAccountId());
        lqw.orderByDesc(AstBalance::getId);
        Page<AstBalanceVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillAccountName(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstBalanceVO getDetail(Long id) {
        AstBalanceVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillAccountName(List.of(vo));
        return vo;
    }

    /**
     * 批量填充展示字段：账号姓名。
     *
     * @param records 账户余额列表
     */
    private void fillAccountName(List<AstBalanceVO> records) {
        Set<Long> accountIds = records.stream()
            .map(AstBalanceVO::getAccountId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> accountMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Account::getRealName, (a, b) -> a));
        for (AstBalanceVO vo : records) {
            vo.setAccountName(accountMap.get(vo.getAccountId()));
        }
    }

}
