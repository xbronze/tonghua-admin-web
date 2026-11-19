package com.tonghua.community.module.account.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.PageResult;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.tonghua.community.common.enums.ErrorCode;
import com.tonghua.community.module.account.api.dto.ChangeApplyAuditReq;
import com.tonghua.community.module.account.api.dto.ChangeApplyReq;
import com.tonghua.community.module.account.api.dto.ChangeApplyVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.Community;
import com.tonghua.community.module.account.entity.CommunityChangeApply;
import com.tonghua.community.module.account.enums.ApplyStatus;
import com.tonghua.community.module.account.enums.EnableStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.CommunityChangeApplyMapper;
import com.tonghua.community.module.account.mapper.CommunityMapper;
import com.tonghua.community.module.account.service.CommunityChangeApplyService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 社区变更申请服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class CommunityChangeApplyServiceImpl implements CommunityChangeApplyService {

    private final CommunityChangeApplyMapper changeApplyMapper;
    private final AccountMapper accountMapper;
    private final CommunityMapper communityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submit(ChangeApplyReq req) {
        Account account = accountMapper.selectById(req.getAccountId());
        if (account == null) {
            throw ErrorCode.ACCOUNT_NOT_REGISTERED.exception();
        }
        if (account.getCommunityId() == null) {
            throw ErrorCode.COMMUNITY_NOT_SELECTED.exception();
        }
        if (account.getCommunityId().equals(req.getToCommunityId())) {
            throw ErrorCode.CHANGE_TARGET_INVALID.exception();
        }
        Community target = communityMapper.selectById(req.getToCommunityId());
        if (target == null || !EnableStatus.ENABLED.name().equals(target.getStatus())) {
            throw ErrorCode.COMMUNITY_DISABLED.exception();
        }
        Long pending = changeApplyMapper.selectCount(Wrappers.<CommunityChangeApply>lambdaQuery()
            .eq(CommunityChangeApply::getAccountId, req.getAccountId())
            .eq(CommunityChangeApply::getStatus, ApplyStatus.PENDING.name()));
        if (pending != null && pending > 0) {
            throw ErrorCode.CHANGE_APPLY_PENDING.exception();
        }
        CommunityChangeApply apply = new CommunityChangeApply();
        apply.setAccountId(req.getAccountId());
        apply.setFromCommunityId(account.getCommunityId());
        apply.setToCommunityId(req.getToCommunityId());
        apply.setReason(req.getReason());
        apply.setStatus(ApplyStatus.PENDING.name());
        changeApplyMapper.insert(apply);
        return apply.getId();
    }

    @Override
    public PageResult<ChangeApplyVO> page(Long accountId, String status, PageQuery pageQuery) {
        LambdaQueryWrapper<CommunityChangeApply> lqw = Wrappers.lambdaQuery();
        lqw.eq(accountId != null, CommunityChangeApply::getAccountId, accountId);
        lqw.eq(StringUtils.isNotBlank(status), CommunityChangeApply::getStatus, status);
        lqw.orderByDesc(CommunityChangeApply::getCreatedAt);
        Page<ChangeApplyVO> page = changeApplyMapper.selectVoPage(pageQuery.build(), lqw);
        List<ChangeApplyVO> records = page.getRecords();
        fillNames(records);
        return PageResult.build(records, page.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void audit(ChangeApplyAuditReq req, Long auditBy) {
        CommunityChangeApply apply = changeApplyMapper.selectById(req.getId());
        if (apply == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!ApplyStatus.PENDING.name().equals(apply.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        if (!approved && StringUtils.isBlank(req.getAuditRemark())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        CommunityChangeApply update = new CommunityChangeApply();
        update.setId(apply.getId());
        update.setStatus(approved ? ApplyStatus.APPROVED.name() : ApplyStatus.REJECTED.name());
        update.setAuditBy(auditBy);
        update.setAuditAt(LocalDateTime.now());
        update.setAuditRemark(req.getAuditRemark());
        changeApplyMapper.updateById(update);
        if (approved) {
            Account account = accountMapper.selectById(apply.getAccountId());
            if (account != null) {
                Account accountUpdate = new Account();
                accountUpdate.setId(account.getId());
                accountUpdate.setCommunityId(apply.getToCommunityId());
                accountMapper.updateById(accountUpdate);
            }
        }
    }

    /**
     * 批量填充账号昵称与社区名称。
     *
     * @param records 申请列表
     */
    private void fillNames(List<ChangeApplyVO> records) {
        if (records.isEmpty()) {
            return;
        }
        Set<Long> accountIds = records.stream()
            .map(ChangeApplyVO::getAccountId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, String> accountNameMap = accountIds.isEmpty() ? Map.of()
            : accountMapper.selectByIds(accountIds).stream()
            .collect(Collectors.toMap(Account::getId, Account::getRealName, (a, b) -> a));

        Set<Long> communityIds = records.stream()
            .flatMap(vo -> Stream.of(vo.getFromCommunityId(), vo.getToCommunityId()))
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        Map<Long, String> communityNameMap = communityIds.isEmpty() ? Map.of()
            : communityMapper.selectByIds(communityIds).stream()
            .collect(Collectors.toMap(Community::getId, Community::getName, (a, b) -> a));

        records.forEach(vo -> {
            vo.setAccountNickname(accountNameMap.get(vo.getAccountId()));
            vo.setFromCommunityName(communityNameMap.get(vo.getFromCommunityId()));
            vo.setToCommunityName(communityNameMap.get(vo.getToCommunityId()));
        });
    }

}
