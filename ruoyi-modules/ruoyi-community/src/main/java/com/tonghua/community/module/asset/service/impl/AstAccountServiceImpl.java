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
import com.tonghua.community.module.asset.api.dto.AstAccountReq;
import com.tonghua.community.module.asset.api.dto.AstAccountVO;
import com.tonghua.community.module.asset.entity.AstAccount;
import com.tonghua.community.module.asset.mapper.AstAccountMapper;
import com.tonghua.community.module.asset.service.AstAccountService;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 权益账户服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class AstAccountServiceImpl implements AstAccountService {

    private final AstAccountMapper mapper;
    private final AccountMapper accountMapper;

    @Override
    public PageResult<AstAccountVO> page(AstAccountReq req, PageQuery pageQuery) {
        LambdaQueryWrapper<AstAccount> lqw = Wrappers.lambdaQuery();
        lqw.eq(req.getAccountId() != null, AstAccount::getAccountId, req.getAccountId());
        lqw.eq(StringUtils.isNotBlank(req.getAssetType()), AstAccount::getAssetType, req.getAssetType());
        lqw.eq(StringUtils.isNotBlank(req.getStatus()), AstAccount::getStatus, req.getStatus());
        lqw.eq(req.getProductId() != null, AstAccount::getProductId, req.getProductId());
        lqw.like(StringUtils.isNotBlank(req.getSourceOrderNo()), AstAccount::getSourceOrderNo, req.getSourceOrderNo());
        lqw.orderByDesc(AstAccount::getId);
        Page<AstAccountVO> page = mapper.selectVoPage(pageQuery.build(), lqw);
        fillAccountName(page.getRecords());
        return PageResult.build(page.getRecords(), page.getTotal());
    }

    @Override
    public AstAccountVO getDetail(Long id) {
        AstAccountVO vo = mapper.selectVoById(id);
        if (vo == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        fillAccountName(List.of(vo));
        return vo;
    }

    /**
     * 批量填充持有账号姓名。
     *
     * @param records 权益账户列表
     */
    private void fillAccountName(List<AstAccountVO> records) {
        Set<Long> accountIds = records.stream()
            .map(AstAccountVO::getAccountId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (accountIds.isEmpty()) {
            return;
        }
        Map<Long, Account> accountMap = accountMapper.selectByIds(accountIds).stream()
            .collect(Collectors.toMap(Account::getId, Function.identity(), (a, b) -> a));
        for (AstAccountVO vo : records) {
            Account account = accountMap.get(vo.getAccountId());
            if (account != null) {
                vo.setAccountName(account.getRealName());
            }
        }
    }

}
