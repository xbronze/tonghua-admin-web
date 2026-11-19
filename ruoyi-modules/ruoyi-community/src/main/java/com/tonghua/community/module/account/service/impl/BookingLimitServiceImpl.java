package com.tonghua.community.module.account.service.impl;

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
import com.tonghua.community.module.account.api.dto.AppealAuditReq;
import com.tonghua.community.module.account.api.dto.AppealReq;
import com.tonghua.community.module.account.api.dto.AppealVO;
import com.tonghua.community.module.account.api.dto.BookingLimitReq;
import com.tonghua.community.module.account.api.dto.BookingLimitVO;
import com.tonghua.community.module.account.entity.Account;
import com.tonghua.community.module.account.entity.Appeal;
import com.tonghua.community.module.account.entity.BookingLimit;
import com.tonghua.community.module.account.enums.ApplyStatus;
import com.tonghua.community.module.account.enums.LimitStatus;
import com.tonghua.community.module.account.mapper.AccountMapper;
import com.tonghua.community.module.account.mapper.AppealMapper;
import com.tonghua.community.module.account.mapper.BookingLimitMapper;
import com.tonghua.community.module.account.service.BookingLimitService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 限制约课与申诉服务实现。
 *
 * @author tonghua
 */
@Service
@RequiredArgsConstructor
public class BookingLimitServiceImpl implements BookingLimitService {

    private final BookingLimitMapper bookingLimitMapper;
    private final AppealMapper appealMapper;
    private final AccountMapper accountMapper;

    @Override
    public PageResult<BookingLimitVO> page(Long accountId, String status, PageQuery pageQuery) {
        LambdaQueryWrapper<BookingLimit> lqw = Wrappers.lambdaQuery();
        lqw.eq(accountId != null, BookingLimit::getAccountId, accountId);
        lqw.eq(StringUtils.isNotBlank(status), BookingLimit::getStatus, status);
        lqw.orderByDesc(BookingLimit::getCreatedAt);
        Page<BookingLimitVO> page = bookingLimitMapper.selectVoPage(pageQuery.build(), lqw);
        List<BookingLimitVO> records = page.getRecords();
        fillAccountNickname(records);
        return PageResult.build(records, page.getTotal());
    }

    @Override
    public BookingLimitVO currentActive(Long accountId) {
        BookingLimitVO vo = bookingLimitMapper.selectVoOne(Wrappers.<BookingLimit>lambdaQuery()
            .eq(BookingLimit::getAccountId, accountId)
            .eq(BookingLimit::getStatus, LimitStatus.ACTIVE.name())
            .gt(BookingLimit::getEndAt, LocalDateTime.now())
            .orderByDesc(BookingLimit::getCreatedAt)
            .last("limit 1"), false);
        if (vo != null) {
            fillAccountNickname(List.of(vo));
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(BookingLimitReq req, Long operatorId) {
        if (!req.getStartAt().isBefore(req.getEndAt())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        if (accountMapper.selectById(req.getAccountId()) == null) {
            throw ErrorCode.ACCOUNT_NOT_REGISTERED.exception();
        }
        BookingLimit entity = MapstructUtils.convert(req, BookingLimit.class);
        entity.setId(null);
        entity.setStatus(LimitStatus.ACTIVE.name());
        if (entity.getNoshowCount() == null) {
            entity.setNoshowCount(0);
        }
        entity.setOperatorId(operatorId);
        bookingLimitMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void release(Long id, Long operatorId) {
        BookingLimit existing = bookingLimitMapper.selectById(id);
        if (existing == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!LimitStatus.ACTIVE.name().equals(existing.getStatus())) {
            throw ErrorCode.LIMIT_NOT_ACTIVE.exception();
        }
        BookingLimit update = new BookingLimit();
        update.setId(id);
        update.setStatus(LimitStatus.RELEASED.name());
        update.setEndAt(LocalDateTime.now());
        update.setOperatorId(operatorId);
        bookingLimitMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitAppeal(AppealReq req) {
        if (accountMapper.selectById(req.getAccountId()) == null) {
            throw ErrorCode.ACCOUNT_NOT_REGISTERED.exception();
        }
        if (req.getLimitId() != null) {
            BookingLimit limit = bookingLimitMapper.selectById(req.getLimitId());
            if (limit == null || !limit.getAccountId().equals(req.getAccountId())) {
                throw ErrorCode.DATA_NOT_FOUND.exception();
            }
        }
        Long pending = appealMapper.selectCount(Wrappers.<Appeal>lambdaQuery()
            .eq(Appeal::getAccountId, req.getAccountId())
            .eq(Appeal::getStatus, ApplyStatus.PENDING.name()));
        if (pending != null && pending > 0) {
            throw ErrorCode.APPEAL_PENDING_EXISTS.exception();
        }
        Appeal entity = new Appeal();
        entity.setAccountId(req.getAccountId());
        entity.setLimitId(req.getLimitId());
        entity.setReason(req.getReason());
        entity.setImages(req.getImages());
        entity.setStatus(ApplyStatus.PENDING.name());
        appealMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public PageResult<AppealVO> pageAppeal(Long accountId, String status, PageQuery pageQuery) {
        LambdaQueryWrapper<Appeal> lqw = Wrappers.lambdaQuery();
        lqw.eq(accountId != null, Appeal::getAccountId, accountId);
        lqw.eq(StringUtils.isNotBlank(status), Appeal::getStatus, status);
        lqw.orderByDesc(Appeal::getCreatedAt);
        Page<AppealVO> page = appealMapper.selectVoPage(pageQuery.build(), lqw);
        List<AppealVO> records = page.getRecords();
        if (!records.isEmpty()) {
            Set<Long> accountIds = records.stream()
                .map(AppealVO::getAccountId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            Map<Long, String> nameMap = accountIds.isEmpty() ? Map.of()
                : accountMapper.selectByIds(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Account::getRealName, (a, b) -> a));
            records.forEach(vo -> vo.setAccountNickname(nameMap.get(vo.getAccountId())));
        }
        return PageResult.build(records, page.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditAppeal(AppealAuditReq req, Long auditBy) {
        Appeal appeal = appealMapper.selectById(req.getId());
        if (appeal == null) {
            throw ErrorCode.DATA_NOT_FOUND.exception();
        }
        if (!ApplyStatus.PENDING.name().equals(appeal.getStatus())) {
            throw ErrorCode.STATE_NOT_ALLOWED.exception();
        }
        boolean approved = Boolean.TRUE.equals(req.getApproved());
        if (!approved && StringUtils.isBlank(req.getAuditRemark())) {
            throw ErrorCode.PARAM_INVALID.exception();
        }
        Appeal update = new Appeal();
        update.setId(appeal.getId());
        update.setStatus(approved ? ApplyStatus.APPROVED.name() : ApplyStatus.REJECTED.name());
        update.setAuditBy(auditBy);
        update.setAuditAt(LocalDateTime.now());
        update.setAuditRemark(req.getAuditRemark());
        appealMapper.updateById(update);
        if (approved && appeal.getLimitId() != null) {
            BookingLimit limit = bookingLimitMapper.selectById(appeal.getLimitId());
            if (limit != null && LimitStatus.ACTIVE.name().equals(limit.getStatus())) {
                BookingLimit limitUpdate = new BookingLimit();
                limitUpdate.setId(limit.getId());
                limitUpdate.setStatus(LimitStatus.RELEASED.name());
                limitUpdate.setEndAt(LocalDateTime.now());
                limitUpdate.setOperatorId(auditBy);
                bookingLimitMapper.updateById(limitUpdate);
            }
        }
    }

    /**
     * 批量填充账号昵称。
     *
     * @param records 限制记录列表
     */
    private void fillAccountNickname(List<BookingLimitVO> records) {
        if (records.isEmpty()) {
            return;
        }
        Set<Long> accountIds = records.stream()
            .map(BookingLimitVO::getAccountId)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        if (accountIds.isEmpty()) {
            return;
        }
        Map<Long, String> nameMap = accountMapper.selectByIds(accountIds).stream()
            .collect(Collectors.toMap(Account::getId, Account::getRealName, (a, b) -> a));
        records.forEach(vo -> vo.setAccountNickname(nameMap.get(vo.getAccountId())));
    }

}
